package url_shortener.agentic_ai.orchestration;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkflowService {
    private static final int MAX_ATTEMPTS = 3;
    private final WorkflowRunRepository runs; private final WorkflowTaskRepository tasks; private final AuditEventRepository audit;
    public WorkflowService(WorkflowRunRepository runs, WorkflowTaskRepository tasks, AuditEventRepository audit) { this.runs=runs; this.tasks=tasks; this.audit=audit; }

    @Transactional
    public WorkflowDtos.RunView create(String requirement) {
        WorkflowRun run = runs.save(new WorkflowRun(requirement));
        addTasks(run); run.waitForApproval("REQUIREMENT_ACCEPTANCE"); event(run, "DECOMPOSED", "Created persisted dependency graph; requirement acceptance is required before agents can execute.");
        return view(run);
    }
    @Transactional
    public WorkflowDtos.RunView approve(Long id, String gate) {
        WorkflowRun run = run(id);
        if (run.getStatus() != WorkflowStatus.WAITING_FOR_APPROVAL || !run.getApprovalGate().equals(gate)) throw new ResponseStatusException(HttpStatus.CONFLICT, "This approval gate is not currently open");
        if (!gate.equals("REQUIREMENT_ACCEPTANCE")) {
            String key = gate.equals("ARCHITECTURE_APPROVAL") ? "architecture" : "release";
            WorkflowTask task = task(id, key); task.start(); task.succeed();
            event(run, "TASK_SUCCEEDED", key + " completed with human approval");
        }
        run.run(); event(run, "APPROVED", gate + " approved by human checkpoint"); return view(run);
    }
    @Transactional
    public WorkflowDtos.RunView advance(Long id) {
        WorkflowRun run = run(id);
        if (run.getStatus() != WorkflowStatus.RUNNING) throw new ResponseStatusException(HttpStatus.CONFLICT, "Workflow is not running");
        List<WorkflowTask> all = tasks.findByRunIdOrderById(id);
        Set<String> done = all.stream().filter(t -> t.getStatus() == TaskStatus.SUCCEEDED).map(WorkflowTask::getKey).collect(Collectors.toSet());
        List<WorkflowTask> ready = all.stream().filter(t -> t.getStatus() == TaskStatus.PENDING && dependenciesMet(t, done)).toList();
        if (ready.isEmpty()) { if (all.stream().allMatch(t -> t.getStatus() == TaskStatus.SUCCEEDED)) { run.complete(); event(run, "COMPLETED", "Release gate passed; end-to-end workflow completed."); } return view(run); }
        WorkflowTask gated = ready.stream().filter(WorkflowTask::isRequiresApproval).findFirst().orElse(null);
        if (gated != null) { String gate = gated.getKey().equals("architecture") ? "ARCHITECTURE_APPROVAL" : "RELEASE_APPROVAL"; run.waitForApproval(gate); event(run, "GATE_OPENED", gate + " required before " + gated.getKey()); return view(run); }
        // All ready tasks form a synchronization batch. A real agent runner may execute them in parallel; outcomes are committed together.
        ready.forEach(task -> { task.start(); task.succeed(); event(run, "TASK_SUCCEEDED", task.getKey() + " completed (attempt " + task.getAttempts() + ")"); });
        return view(run);
    }
    @Transactional
    public WorkflowDtos.RunView recordFailure(Long id, String key, String reason) {
        WorkflowRun run = run(id); WorkflowTask task = task(id, key);
        if (run.getStatus() != WorkflowStatus.RUNNING) throw new ResponseStatusException(HttpStatus.CONFLICT, "Workflow is not running");
        task.start(); task.fail(); event(run, "TASK_FAILED", key + ": " + reason);
        if (task.getAttempts() < MAX_ATTEMPTS) { task.retry(); event(run, "RETRY_SCHEDULED", key + " retry " + task.getAttempts() + " of " + MAX_ATTEMPTS); }
        else { run.safeStop(); event(run, "SAFE_STOP", key + " exhausted bounded retries; human intervention required."); }
        return view(run);
    }
    @Transactional
    public WorkflowDtos.RunView rollback(Long id, String reason) {
        WorkflowRun run = run(id); tasks.findByRunIdOrderById(id).forEach(WorkflowTask::rollback); run.safeStop(); event(run, "ROLLBACK", reason); return view(run);
    }
    @Transactional
    public WorkflowDtos.RunView revise(Long id, String requirement, String reason) {
        WorkflowRun run = run(id); run.revise(requirement);
        tasks.findByRunIdOrderById(id).forEach(WorkflowTask::reset); run.waitForApproval("REQUIREMENT_ACCEPTANCE");
        event(run, "REPLANNED", "Revision " + run.getRevision() + ": " + reason + ". Downstream work invalidated and reset."); return view(run);
    }
    @Transactional(readOnly = true)
    public WorkflowDtos.RunView get(Long id) { return view(run(id)); }
    @Transactional(readOnly = true)
    public WorkflowDtos.Metrics metrics() {
        List<WorkflowRun> all = runs.findAll(); long completed = all.stream().filter(r -> r.getStatus()==WorkflowStatus.COMPLETED).count();
        long retries = audit.findAll().stream().filter(e -> e.getEventType().equals("RETRY_SCHEDULED")).count(); long rollbacks = audit.findAll().stream().filter(e -> e.getEventType().equals("ROLLBACK")).count();
        double latency = all.stream().filter(r -> r.getCompletedAt()!=null).mapToLong(r -> Duration.between(r.getCreatedAt(), r.getCompletedAt()).toSeconds()).average().orElse(0);
        return new WorkflowDtos.Metrics(all.size(), completed, all.isEmpty()?0:(double)completed/all.size(), retries, rollbacks, latency);
    }
    private void addTasks(WorkflowRun run) {
        tasks.saveAll(List.of(new WorkflowTask(run,"requirements","Normalize requirement and risks",null,false), new WorkflowTask(run,"architecture","Produce architecture and ADR", "requirements",true), new WorkflowTask(run,"implementation","Implement scoped change", "architecture",false), new WorkflowTask(run,"testing","Execute unit and integration validation", "architecture",false), new WorkflowTask(run,"documentation","Generate API and operating documentation", "architecture",false), new WorkflowTask(run,"release","Assess release readiness", "implementation,testing,documentation",true)));
    }
    private boolean dependenciesMet(WorkflowTask task, Set<String> done) { return task.getDependsOn()==null || Arrays.stream(task.getDependsOn().split(",")).allMatch(done::contains); }
    private WorkflowRun run(Long id) { return runs.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Workflow run not found")); }
    private WorkflowTask task(Long runId, String key) { return tasks.findByRunIdOrderById(runId).stream().filter(t -> t.getKey().equals(key)).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Workflow task not found")); }
    private void event(WorkflowRun run, String type, String detail) { audit.save(new AuditEvent(run,type,detail)); }
    private WorkflowDtos.RunView view(WorkflowRun run) { return new WorkflowDtos.RunView(run.getId(),run.getRequirement(),run.getStatus(),run.getRevision(),run.getApprovalGate(),tasks.findByRunIdOrderById(run.getId()).stream().map(t -> new WorkflowDtos.TaskView(t.getKey(),t.getTitle(),t.getDependsOn(),t.getStatus(),t.getAttempts(),t.isRequiresApproval())).toList(),audit.findByRunIdOrderByOccurredAt(run.getId()).stream().map(e -> new WorkflowDtos.AuditView(e.getOccurredAt(),e.getEventType(),e.getDetail())).toList()); }
}

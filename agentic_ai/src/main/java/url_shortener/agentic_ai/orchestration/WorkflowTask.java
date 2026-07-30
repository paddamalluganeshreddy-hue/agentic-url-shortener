package url_shortener.agentic_ai.orchestration;

import jakarta.persistence.*;

@Entity
public class WorkflowTask {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private WorkflowRun run;
    @Column(name = "task_key", nullable = false) private String key;
    @Column(nullable = false) private String title;
    @Column(length = 512) private String dependsOn; // comma-separated task keys: an explicit, persisted dependency graph
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TaskStatus status = TaskStatus.PENDING;
    @Column(nullable = false) private int attempts;
    @Column(nullable = false) private boolean requiresApproval;
    protected WorkflowTask() { }
    public WorkflowTask(WorkflowRun run, String key, String title, String dependsOn, boolean requiresApproval) { this.run=run; this.key=key; this.title=title; this.dependsOn=dependsOn; this.requiresApproval=requiresApproval; }
    public Long getId() { return id; } public String getKey() { return key; } public String getTitle() { return title; } public String getDependsOn() { return dependsOn; } public TaskStatus getStatus() { return status; } public int getAttempts() { return attempts; } public boolean isRequiresApproval() { return requiresApproval; }
    public void start() { status = TaskStatus.RUNNING; attempts++; } public void succeed() { status = TaskStatus.SUCCEEDED; } public void fail() { status = TaskStatus.FAILED; } public void retry() { status = TaskStatus.PENDING; } public void reset() { status = TaskStatus.PENDING; attempts = 0; }
    public void rollback() { if (status == TaskStatus.SUCCEEDED) status = TaskStatus.ROLLED_BACK; }
}

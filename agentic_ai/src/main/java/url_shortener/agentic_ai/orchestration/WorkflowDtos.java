package url_shortener.agentic_ai.orchestration;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
public final class WorkflowDtos {
    private WorkflowDtos() { }
    public record CreateRunRequest(@NotBlank String requirement) { }
    public record ReviseRequest(@NotBlank String requirement, @NotBlank String reason) { }
    public record TaskView(String key, String title, String dependsOn, TaskStatus status, int attempts, boolean requiresApproval) { }
    public record AuditView(Instant occurredAt, String eventType, String detail) { }
    public record RunView(Long id, String requirement, WorkflowStatus status, int revision, String approvalGate, List<TaskView> tasks, List<AuditView> audit) { }
    public record Metrics(long totalRuns, long completedRuns, double successRate, long retryCount, long rollbackCount, double averageEndToEndLatencySeconds) { }
}

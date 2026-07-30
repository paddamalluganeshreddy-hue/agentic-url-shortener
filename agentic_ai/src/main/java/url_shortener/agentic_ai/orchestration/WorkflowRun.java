package url_shortener.agentic_ai.orchestration;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class WorkflowRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 2000) private String requirement;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private WorkflowStatus status = WorkflowStatus.DRAFT;
    @Column(nullable = false) private int revision = 1;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    private Instant completedAt;
    @Column(length = 512) private String approvalGate;
    protected WorkflowRun() { }
    public WorkflowRun(String requirement) { this.requirement = requirement; }
    public Long getId() { return id; } public String getRequirement() { return requirement; } public WorkflowStatus getStatus() { return status; }
    public int getRevision() { return revision; } public Instant getCreatedAt() { return createdAt; } public Instant getCompletedAt() { return completedAt; } public String getApprovalGate() { return approvalGate; }
    public void waitForApproval(String gate) { status = WorkflowStatus.WAITING_FOR_APPROVAL; approvalGate = gate; }
    public void run() { status = WorkflowStatus.RUNNING; approvalGate = null; }
    public void safeStop() { status = WorkflowStatus.SAFE_STOPPED; }
    public void complete() { status = WorkflowStatus.COMPLETED; completedAt = Instant.now(); }
    public void revise(String requirement) { this.requirement = requirement; revision++; status = WorkflowStatus.DRAFT; approvalGate = null; completedAt = null; }
}

package url_shortener.agentic_ai.orchestration;

import jakarta.persistence.*;
import java.time.Instant;
@Entity
public class AuditEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private WorkflowRun run;
    @Column(nullable = false, updatable = false) private Instant occurredAt = Instant.now();
    @Column(nullable = false) private String eventType;
    @Column(nullable = false, length = 2000) private String detail;
    protected AuditEvent() { } public AuditEvent(WorkflowRun run, String eventType, String detail) { this.run=run; this.eventType=eventType; this.detail=detail; }
    public Instant getOccurredAt() { return occurredAt; } public String getEventType() { return eventType; } public String getDetail() { return detail; }
}

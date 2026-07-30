package url_shortener.agentic_ai.orchestration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
interface WorkflowRunRepository extends JpaRepository<WorkflowRun, Long> { }
interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> { List<WorkflowTask> findByRunIdOrderById(Long runId); }
interface AuditEventRepository extends JpaRepository<AuditEvent, Long> { List<AuditEvent> findByRunIdOrderByOccurredAt(Long runId); }

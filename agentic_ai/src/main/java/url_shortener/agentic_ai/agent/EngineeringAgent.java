package url_shortener.agentic_ai.agent;

import org.springframework.stereotype.Service;
import url_shortener.agentic_ai.orchestration.WorkflowDtos;
import url_shortener.agentic_ai.orchestration.WorkflowStatus;
import url_shortener.agentic_ai.orchestration.WorkflowService;

import java.util.Objects;

/**
 * Autonomous worker for the SDLC graph. It advances every task that policy permits,
 * but deliberately cannot approve a human governance gate.
 */
@Service
public class EngineeringAgent {
    private final WorkflowService workflows;

    public EngineeringAgent(WorkflowService workflows) {
        this.workflows = workflows;
    }

    /** Creates a full requirement-to-release workflow and runs until human oversight is required. */
    public WorkflowDtos.RunView acceptWork(String requirement) {
        WorkflowDtos.RunView run = workflows.create(requirement);
        return runUntilBlocked(run.id());
    }

    /** Resumes agent work after a human has approved the current gate. */
    public WorkflowDtos.RunView resume(Long workflowId) {
        return runUntilBlocked(workflowId);
    }

    private WorkflowDtos.RunView runUntilBlocked(Long workflowId) {
        WorkflowDtos.RunView current = workflows.get(workflowId);
        // A waiting approval is an intentional safe pause, not an agent failure.
        while (current.status() == WorkflowStatus.RUNNING) {
            WorkflowDtos.RunView next = workflows.advance(workflowId);
            if (next.status() == current.status()
                    && next.tasks().equals(current.tasks())
                    && Objects.equals(next.approvalGate(), current.approvalGate())) {
                break; // Defensive stop if an executor cannot make progress.
            }
            current = next;
        }
        return current;
    }
}

package url_shortener.agentic_ai.agent;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import url_shortener.agentic_ai.orchestration.WorkflowDtos;

/** API boundary for delegating a requirement to the engineering agent. */
@RestController
@RequestMapping("/api/agent")
@Tag(name = "Engineering agent", description = "Delegates requirements to the governed autonomous SDLC agent")
public class EngineeringAgentController {
    private final EngineeringAgent agent;

    public EngineeringAgentController(EngineeringAgent agent) {
        this.agent = agent;
    }

    @PostMapping("/work")
    public ResponseEntity<WorkflowDtos.RunView> delegate(@Valid @RequestBody WorkflowDtos.CreateRunRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agent.acceptWork(request.requirement()));
    }

    @PostMapping("/work/{workflowId}/resume")
    public WorkflowDtos.RunView resume(@PathVariable Long workflowId) {
        return agent.resume(workflowId);
    }
}

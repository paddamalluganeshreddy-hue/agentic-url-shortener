package url_shortener.agentic_ai.orchestration;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflows")
@Tag(name = "Workflow governance", description = "Stateful SDLC workflow, approvals, audit, rollback, and metrics")
public class WorkflowController {
    private final WorkflowService service;
    public WorkflowController(WorkflowService service) { this.service = service; }
    @PostMapping ResponseEntity<WorkflowDtos.RunView> create(@Valid @RequestBody WorkflowDtos.CreateRunRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request.requirement())); }
    @GetMapping("/{id}") WorkflowDtos.RunView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping("/{id}/approvals/{gate}") WorkflowDtos.RunView approve(@PathVariable Long id, @PathVariable String gate) { return service.approve(id, gate); }
    @PostMapping("/{id}/advance") WorkflowDtos.RunView advance(@PathVariable Long id) { return service.advance(id); }
    @PostMapping("/{id}/tasks/{key}/fail") WorkflowDtos.RunView fail(@PathVariable Long id, @PathVariable String key, @RequestParam String reason) { return service.recordFailure(id,key,reason); }
    @PostMapping("/{id}/rollback") WorkflowDtos.RunView rollback(@PathVariable Long id, @RequestParam String reason) { return service.rollback(id,reason); }
    @PutMapping("/{id}/requirement") WorkflowDtos.RunView revise(@PathVariable Long id, @Valid @RequestBody WorkflowDtos.ReviseRequest request) { return service.revise(id,request.requirement(),request.reason()); }
    @GetMapping("/metrics") WorkflowDtos.Metrics metrics() { return service.metrics(); }
}

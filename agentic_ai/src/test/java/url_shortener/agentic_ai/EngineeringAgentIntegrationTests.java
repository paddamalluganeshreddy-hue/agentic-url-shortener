package url_shortener.agentic_ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import url_shortener.agentic_ai.agent.EngineeringAgent;
import url_shortener.agentic_ai.orchestration.WorkflowStatus;
import url_shortener.agentic_ai.orchestration.WorkflowService;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class EngineeringAgentIntegrationTests {
    @Autowired EngineeringAgent agent;
    @Autowired WorkflowService workflows;

    @Test
    void agentExecutesWholeLifecycleButStopsAtHumanGovernanceGates() {
        var run = agent.acceptWork("Create campaign short links");
        assertThat(run.approvalGate()).isEqualTo("REQUIREMENT_ACCEPTANCE");

        workflows.approve(run.id(), "REQUIREMENT_ACCEPTANCE");
        run = agent.resume(run.id());
        assertThat(run.approvalGate()).isEqualTo("ARCHITECTURE_APPROVAL");

        workflows.approve(run.id(), "ARCHITECTURE_APPROVAL");
        run = agent.resume(run.id());
        assertThat(run.approvalGate()).isEqualTo("RELEASE_APPROVAL");

        workflows.approve(run.id(), "RELEASE_APPROVAL");
        assertThat(agent.resume(run.id()).status()).isEqualTo(WorkflowStatus.COMPLETED);
    }
}

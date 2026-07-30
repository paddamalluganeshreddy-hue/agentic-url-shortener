package url_shortener.agentic_ai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import url_shortener.agentic_ai.orchestration.*;
import url_shortener.agentic_ai.url.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class UrlAndWorkflowIntegrationTests {
    @Autowired UrlService urls;
    @Autowired WorkflowService workflows;

    @Test
    void shortUrlTracksRedirectsAndAnalytics() {
        ShortUrl created = urls.create(new UrlDtos.CreateUrlRequest("https://example.org/very/long/path", "demoLink", null));
        urls.resolveAndTrack(created.getCode(), "https://search.example");
        urls.resolveAndTrack(created.getCode(), null);
        UrlDtos.AnalyticsResponse analytics = urls.analytics(created.getCode());
        assertThat(analytics.totalClicks()).isEqualTo(2);
        assertThat(analytics.referrers()).containsEntry("direct", 1L).containsEntry("https://search.example", 1L);
    }

    @Test
    void workflowRequiresGatesAndCompletesAfterParallelBatch() {
        var run = workflows.create("Add a branded short-link capability");
        assertThat(run.status()).isEqualTo(WorkflowStatus.WAITING_FOR_APPROVAL);
        run = workflows.approve(run.id(), "REQUIREMENT_ACCEPTANCE");
        run = workflows.advance(run.id()); // requirements
        run = workflows.advance(run.id()); // opens architecture gate
        assertThat(run.approvalGate()).isEqualTo("ARCHITECTURE_APPROVAL");
        run = workflows.approve(run.id(), "ARCHITECTURE_APPROVAL");
        run = workflows.advance(run.id()); // implementation, test, documentation synchronization batch
        run = workflows.advance(run.id()); // opens release gate
        run = workflows.approve(run.id(), "RELEASE_APPROVAL");
        run = workflows.advance(run.id());
        assertThat(run.status()).isEqualTo(WorkflowStatus.COMPLETED);
        assertThat(run.audit()).extracting(WorkflowDtos.AuditView::eventType).contains("DECOMPOSED", "APPROVED", "COMPLETED");
    }
}

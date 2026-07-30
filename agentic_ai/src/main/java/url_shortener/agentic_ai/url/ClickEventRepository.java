package url_shortener.agentic_ai.url;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> { long countByShortUrlId(Long shortUrlId); List<ClickEvent> findByShortUrlIdAndClickedAtAfter(Long shortUrlId, Instant after); }

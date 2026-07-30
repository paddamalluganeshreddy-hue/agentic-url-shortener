package url_shortener.agentic_ai.url;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Map;

public final class UrlDtos {
    private UrlDtos() { }
    public record CreateUrlRequest(@NotBlank @Size(max = 2048) @Pattern(regexp = "https?://.+", message = "url must use http or https") String url,
                                   @Pattern(regexp = "[A-Za-z0-9_-]{4,32}", message = "customAlias must be 4-32 URL-safe characters") String customAlias,
                                   @Future Instant expiresAt) { }
    public record UrlResponse(String code, String shortUrl, String destinationUrl, Instant createdAt, Instant expiresAt) { }
    public record AnalyticsResponse(String code, long totalClicks, long clicksLast24Hours, Map<String, Long> referrers) { }
}

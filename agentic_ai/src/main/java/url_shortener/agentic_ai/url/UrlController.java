package url_shortener.agentic_ai.url;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@RestController
@Tag(name = "URL shortener", description = "Create, resolve, and analyse shortened URLs")
public class UrlController {
    private final UrlService service;
    public UrlController(UrlService service) { this.service = service; }
    @PostMapping("/api/urls")
    @Operation(summary = "Create a short URL")
    ResponseEntity<UrlDtos.UrlResponse> create(@Valid @RequestBody UrlDtos.CreateUrlRequest request, HttpServletRequest http) {
        ShortUrl url = service.create(request);
        return ResponseEntity.created(URI.create(http.getRequestURL().toString() + "/" + url.getCode())).body(toResponse(url, http));
    }
    @GetMapping("/api/urls/{code}/analytics") @Operation(summary = "Get URL click analytics") UrlDtos.AnalyticsResponse analytics(@PathVariable String code) { return service.analytics(code); }
    @GetMapping("/{code:[A-Za-z0-9_-]{4,32}}") @Operation(summary = "Redirect to the destination URL and record a click") ResponseEntity<Void> redirect(@PathVariable String code, @RequestHeader(value = "Referer", required = false) String referrer) {
        ShortUrl url = service.resolveAndTrack(code, referrer);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url.getDestinationUrl())).build();
    }
    private UrlDtos.UrlResponse toResponse(ShortUrl url, HttpServletRequest http) {
        return new UrlDtos.UrlResponse(url.getCode(), http.getRequestURL().toString().replace("/api/urls", "/") + url.getCode(), url.getDestinationUrl(), url.getCreatedAt(), url.getExpiresAt());
    }
}

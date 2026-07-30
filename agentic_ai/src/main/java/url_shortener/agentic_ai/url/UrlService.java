package url_shortener.agentic_ai.url;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.net.URI;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UrlService {
    private static final char[] ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz".toCharArray();
    private final SecureRandom random = new SecureRandom();
    private final ShortUrlRepository urls; private final ClickEventRepository clicks;
    public UrlService(ShortUrlRepository urls, ClickEventRepository clicks) { this.urls = urls; this.clicks = clicks; }

    @Transactional
    public ShortUrl create(UrlDtos.CreateUrlRequest request) {
        URI uri;
        try { uri = URI.create(request.url()); } catch (IllegalArgumentException e) { throw badRequest("Invalid destination URL"); }
        if (uri.getHost() == null || uri.getUserInfo() != null) throw badRequest("Destination URL must include a host and cannot include credentials");
        String code = request.customAlias() == null ? nextCode() : request.customAlias();
        if (urls.existsByCode(code)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Short code is already in use");
        try { return urls.save(new ShortUrl(code, request.url(), request.expiresAt())); }
        catch (DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Short code is already in use"); }
    }
    @Transactional
    public ShortUrl resolveAndTrack(String code, String referrer) {
        ShortUrl url = urls.findByCode(code).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"));
        if (url.isExpired()) throw new ResponseStatusException(HttpStatus.GONE, "Short URL has expired");
        url.registerClick(); clicks.save(new ClickEvent(url, referrer == null ? "direct" : referrer.substring(0, Math.min(128, referrer.length()))));
        return url;
    }
    @Transactional(readOnly = true)
    public UrlDtos.AnalyticsResponse analytics(String code) {
        ShortUrl url = urls.findByCode(code).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"));
        var recent = clicks.findByShortUrlIdAndClickedAtAfter(url.getId(), Instant.now().minus(Duration.ofHours(24)));
        Map<String, Long> referrers = recent.stream().collect(Collectors.groupingBy(ClickEvent::getReferrer, Collectors.counting()));
        return new UrlDtos.AnalyticsResponse(code, clicks.countByShortUrlId(url.getId()), recent.size(), referrers);
    }
    private String nextCode() { StringBuilder out = new StringBuilder(8); do { out.setLength(0); for (int i=0;i<8;i++) out.append(ALPHABET[random.nextInt(ALPHABET.length)]); } while (urls.existsByCode(out.toString())); return out.toString(); }
    private ResponseStatusException badRequest(String detail) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, detail); }
}

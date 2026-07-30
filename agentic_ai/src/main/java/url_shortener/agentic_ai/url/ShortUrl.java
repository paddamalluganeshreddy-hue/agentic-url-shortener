package url_shortener.agentic_ai.url;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "short_urls", indexes = @Index(name = "idx_short_url_code", columnList = "code", unique = true))
public class ShortUrl {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 32) private String code;
    @Column(nullable = false, length = 2048) private String destinationUrl;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    private Instant expiresAt;
    @Column(nullable = false) private long clickCount;

    protected ShortUrl() { }
    public ShortUrl(String code, String destinationUrl, Instant expiresAt) {
        this.code = code; this.destinationUrl = destinationUrl; this.expiresAt = expiresAt; this.createdAt = Instant.now();
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getDestinationUrl() { return destinationUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public long getClickCount() { return clickCount; }
    public void registerClick() { clickCount++; }
    public boolean isExpired() { return expiresAt != null && !expiresAt.isAfter(Instant.now()); }
}

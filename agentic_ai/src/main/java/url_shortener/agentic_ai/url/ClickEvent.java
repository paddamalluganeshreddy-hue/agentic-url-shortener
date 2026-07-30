package url_shortener.agentic_ai.url;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "click_events")
public class ClickEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) private ShortUrl shortUrl;
    @Column(nullable = false, updatable = false) private Instant clickedAt = Instant.now();
    @Column(length = 128) private String referrer;

    protected ClickEvent() { }
    public ClickEvent(ShortUrl shortUrl, String referrer) { this.shortUrl = shortUrl; this.referrer = referrer; }
    public Instant getClickedAt() { return clickedAt; }
    public String getReferrer() { return referrer; }
}

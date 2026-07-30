package url_shortener.agentic_ai.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    OpenAPI urlShortenerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Agentic URL Shortener API")
                .version("v1")
                .description("URL shortening, analytics, and governed engineering-agent workflow APIs.")
                .license(new License().name("Prototype")));
    }
}

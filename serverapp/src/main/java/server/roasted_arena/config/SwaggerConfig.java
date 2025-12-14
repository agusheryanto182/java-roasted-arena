package server.roasted_arena.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI roastedArenaAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Roasted Arena API")
                        .description("API documentation for Roasted Arena project")
                        .version("1.0.0"));
    }
}

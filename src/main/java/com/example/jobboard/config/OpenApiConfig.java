package com.example.jobboard.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String scheme = "X-API-Key";
        return new OpenAPI()
            .info(new Info()
                .title("Job Board API")
                .version("1.0.0")
                .description("""
                    REST API for a job posting platform.
                    Companies publish vacancies, candidates apply, recruiters track the pipeline.

                    **Authentication:** Every request requires header `X-API-Key: demo-key-2026`

                    Click **Authorize** and enter `demo-key-2026` to unlock all endpoints.

                    **Business rule:** A candidate may have at most one active application
                    (status PENDING or SHORTLIST) per job posting. A second application returns 409.
                    """))
            .addSecurityItem(new SecurityRequirement().addList(scheme))
            .components(new Components()
                .addSecuritySchemes(scheme,
                    new SecurityScheme()
                        .name("X-API-Key")
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER)
                        .description("Enter: demo-key-2026")));
    }
}

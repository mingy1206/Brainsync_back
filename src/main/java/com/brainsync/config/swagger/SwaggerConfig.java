package com.brainsync.config.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI brainsyncOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BrainSync API")
                        .description("BrainSync 백엔드 API 문서")
                        .version("v1.0.0"));
    }

    @Bean
    public GroupedOpenApi brainsyncApi() {
        return GroupedOpenApi.builder()
                .group("brainsync")
                .packagesToScan("com.brainsync.api")
                .build();
    }
}


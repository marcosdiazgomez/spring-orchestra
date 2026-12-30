package com.orchestra.mx.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI apiOrchestraOpenApi() {
		return new OpenAPI().info(new Info()
			.title("API Orchestra")
			.description("Documentación de la API Orchestra")
			.version("v1"));
	}

}

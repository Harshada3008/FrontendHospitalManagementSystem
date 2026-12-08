package com.Team9.frontend.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
@Configuration
public class ApiConfig {
    @Bean
    public RestClient backendClient(@Value("${backend.api.url}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }
}

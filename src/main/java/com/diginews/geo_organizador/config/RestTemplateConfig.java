package com.diginews.geo_organizador.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate nominatimRestTemplate(RestTemplateBuilder builder) {
        // Interceptor para obrigar User-Agent no Nominatim público
        ClientHttpRequestInterceptor userAgent = (req, body, exec) -> {
            req.getHeaders().set("User-Agent", "geo-organizador-app"); // personalize
            return exec.execute(req, body);
        };

        return builder
                .additionalInterceptors(List.of(userAgent))
                .build();
    }
}
package com.edustream.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Routes de la passerelle (port 8080), point d'entrée unique de l'API.
 *
 *   /api/cours/**     ->  course-service   (8081)
 *   /api/examens/**   ->  exam-service     (8082)
 *   /api/copies/**    ->  exam-service     (8082)
 *
 * Les routes de grading-service et notification-service sont ajoutées avec eux (phases 4 et 5).
 */
@Configuration
public class RoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder,
                               @Value("${service.cours.url}") String coursUrl,
                               @Value("${service.examens.url}") String examensUrl) {
        return builder.routes()
                .route("cours", r -> r.path("/api/cours/**").uri(coursUrl))
                .route("examens", r -> r.path("/api/examens/**").uri(examensUrl))
                .route("copies", r -> r.path("/api/copies/**").uri(examensUrl))
                .build();
    }
}

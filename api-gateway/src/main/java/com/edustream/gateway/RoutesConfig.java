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
 *   /api/corriges/**  ->  grading-service  (8083)
 *   /api/notes/**     ->  grading-service  (8083)
 *
 * La route de notification-service est ajoutée avec lui (phase 5).
 */
@Configuration
public class RoutesConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder,
                               @Value("${service.cours.url}") String coursUrl,
                               @Value("${service.examens.url}") String examensUrl,
                               @Value("${service.notes.url}") String notesUrl) {
        return builder.routes()
                .route("cours", r -> r.path("/api/cours/**").uri(coursUrl))
                .route("examens", r -> r.path("/api/examens/**").uri(examensUrl))
                .route("copies", r -> r.path("/api/copies/**").uri(examensUrl))
                .route("corriges", r -> r.path("/api/corriges/**").uri(notesUrl))
                .route("notes", r -> r.path("/api/notes/**").uri(notesUrl))
                .build();
    }
}

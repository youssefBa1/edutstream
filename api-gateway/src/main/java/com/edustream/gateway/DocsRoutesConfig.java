package com.edustream.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expose les descriptions OpenAPI des services à travers la gateway,
 * pour que l'interface Swagger de la gateway (http://localhost:8080/swagger-ui.html)
 * puisse les lire sans problème de CORS.
 *
 *   /docs/cours/v3/api-docs    ->  course-service  /v3/api-docs
 *   /docs/examens/v3/api-docs  ->  exam-service    /v3/api-docs
 *   /docs/notes/v3/api-docs    ->  grading-service /v3/api-docs
 *   /docs/notifications/v3/api-docs -> notification-service /v3/api-docs
 */
@Configuration
public class DocsRoutesConfig {

    @Bean
    public RouteLocator docsRoutes(RouteLocatorBuilder builder,
                                   @Value("${service.cours.url}") String coursUrl,
                                   @Value("${service.examens.url}") String examensUrl,
                                   @Value("${service.notes.url}") String notesUrl,
                                   @Value("${service.notifications.url}") String notificationsUrl) {
        return builder.routes()
                .route("docs-cours", r -> r.path("/docs/cours/**")
                        .filters(f -> f.rewritePath("/docs/cours/(?<segment>.*)", "/${segment}"))
                        .uri(coursUrl))
                .route("docs-examens", r -> r.path("/docs/examens/**")
                        .filters(f -> f.rewritePath("/docs/examens/(?<segment>.*)", "/${segment}"))
                        .uri(examensUrl))
                .route("docs-notes", r -> r.path("/docs/notes/**")
                        .filters(f -> f.rewritePath("/docs/notes/(?<segment>.*)", "/${segment}"))
                        .uri(notesUrl))
                .route("docs-notifications", r -> r.path("/docs/notifications/**")
                        .filters(f -> f.rewritePath("/docs/notifications/(?<segment>.*)", "/${segment}"))
                        .uri(notificationsUrl))
                .build();
    }
}

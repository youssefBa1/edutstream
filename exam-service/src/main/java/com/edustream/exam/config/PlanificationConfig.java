package com.edustream.exam.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Active les tâches planifiées (service/TachesPlanifiees) : republication et remise automatique. */
@Configuration
@EnableScheduling
public class PlanificationConfig {
}

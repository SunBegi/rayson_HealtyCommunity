package com.health.entity.AiEntity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HealthAssessment {
    private boolean healthy;
    private String advice;
}
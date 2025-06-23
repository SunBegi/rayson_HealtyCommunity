package com.health.dto.Edamam;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: MetabolicProfile
 * @Description:
 * @Date: 2025-06-08 10:58
 * @Version: 1.0
 */
@Data
public class MetabolicProfile {
private String gender;
private Double  height;
private Double  weight;
private Integer  age;
    @JsonProperty("activity-level")
    private String activityLevel;

}
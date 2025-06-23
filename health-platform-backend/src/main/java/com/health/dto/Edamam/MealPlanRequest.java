package com.health.dto.Edamam;

import lombok.Data;
import java.util.Map;

@Data
public class MealPlanRequest {
    private int size; // 生成天数（1-7）
    private MetabolicProfile profile; // 新增 profile 字段
    private Plan plan; // 新增 Plan 嵌套对象
}
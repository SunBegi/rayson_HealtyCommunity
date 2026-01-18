package com.health.controller.user;

import com.health.common.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 黄日盛
 * @ClassName: HelpCenterController
 * @Description: 帮助中心控制器
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@RestController
@RequestMapping("/api/help")
@Tag(name = "帮助中心", description = "帮助中心相关接口")
@Slf4j
public class HelpCenterController {

    // 帮助中心功能已移除，使用静态数据

}

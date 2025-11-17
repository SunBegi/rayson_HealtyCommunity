package com.health.controller.user;

import com.health.common.Result;
import com.health.repository.UserBlockRepository;
import com.health.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "用户拉黑", description = "用户拉黑相关接口")
public class UserBlockController {

    private final UserBlockRepository userBlockRepository;
    private final JwtUtil jwtUtil;

    @Operation(summary = "拉黑用户")
    @Transactional
    @PostMapping("/{blockedId}/block")
    public Result<Void> block(@PathVariable Long blockedId, @RequestHeader("Authorization") String token) {
        Long blockerId = jwtUtil.getUserFromToken(token.replace("Bearer ", "")).getId();
        if (!userBlockRepository.existsByBlockerIdAndBlockedId(blockerId, blockedId)) {
            com.health.entity.UserBlock block = new com.health.entity.UserBlock();
            block.setBlockerId(blockerId);
            block.setBlockedId(blockedId);
            userBlockRepository.save(block);
        }
        return Result.success();
    }

    @Operation(summary = "取消拉黑")
    @Transactional
    @DeleteMapping("/{blockedId}/block")
    public Result<Void> unblock(@PathVariable Long blockedId, @RequestHeader("Authorization") String token) {
        Long blockerId = jwtUtil.getUserFromToken(token.replace("Bearer ", "")).getId();
        userBlockRepository.deleteByBlockerIdAndBlockedId(blockerId, blockedId);
        return Result.success();
    }

    @Operation(summary = "查询我拉黑的用户ID列表")
    @GetMapping("/blocked/list")
    public Result<java.util.List<Long>> listBlocked(@RequestHeader("Authorization") String token) {
        Long blockerId = jwtUtil.getUserFromToken(token.replace("Bearer ", "")).getId();
        return Result.success(userBlockRepository.findBlockedIdsByBlocker(blockerId));
    }

    @Operation(summary = "查询谁拉黑了我（我被哪些人拉黑）")
    @GetMapping("/blocked/me")
    public Result<java.util.List<Long>> whoBlockedMe(@RequestHeader("Authorization") String token) {
        Long blockedId = jwtUtil.getUserFromToken(token.replace("Bearer ", "")).getId();
        return Result.success(userBlockRepository.findWhoBlockedMe(blockedId));
    }
}



package com.health.service.Audit;

import com.health.common.PageResult;
import com.health.dto.audit.AuditHistoryDTO;
import com.health.dto.audit.AuditStatisticsDTO;
import org.springframework.data.domain.Pageable;
import java.io.OutputStream;
import java.util.List;

public interface AuditHistoryService {

    /**
     * 分页查询审核历史记录（支持多条件筛选）
     * @param status 审核状态（字符串，需转换为枚举）
     * @param auditType 审核类型（AI/HUMAN）
     * @param timeRange 时间范围（today/week/month）
     * @param auditor 审核员ID或姓名
     * @param pageable 分页参数
     * @return 分页结果
     */
    PageResult<AuditHistoryDTO> getAuditHistory(
            String status,
            String auditType,
            String timeRange,
            String auditor,
            Pageable pageable);

    /**
     * 获取审核统计数据
     * @return 统计DTO
     */
    AuditStatisticsDTO getAuditHistoryStatistics();

    /**
     * 导出审核历史记录
     * @param status 审核状态
     * @param auditType 审核类型
     * @param timeRange 时间范围
     * @param auditor 审核员
     * @param outputStream 输出流（用于写入Excel）
     */
    void exportAuditHistory(
            String status,
            String auditType,
            String timeRange,
            String auditor,
            OutputStream outputStream);

    /**
     * 删除单个审核记录
     * @param id 审核记录ID
     */
    void deleteAuditLog(Long id);

    /**
     * 批量删除审核记录
     * @param ids 审核记录ID列表
     */
    void deleteAuditLogs(List<Long> ids);
}
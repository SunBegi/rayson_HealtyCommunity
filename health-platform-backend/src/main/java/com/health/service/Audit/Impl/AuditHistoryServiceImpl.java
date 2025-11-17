package com.health.service.Audit.Impl;

import com.health.common.PageResult;
import com.health.dto.audit.AuditHistoryDTO;
import com.health.dto.audit.AuditStatisticsDTO;
import com.health.entity.ArticleComment;
import com.health.entity.Audit.AuditLog;
import com.health.entity.User;
import com.health.enums.CommentAuditStatus;
import com.health.repository.Admin.AdminRepository;
import com.health.repository.Audit.AuditLogRepository;
import com.health.repository.CommentRepository;
import com.health.repository.UserRepository;
import com.health.service.Audit.AuditHistoryService;
import com.health.utils.PageUtils;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.OutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.temporal.TemporalAdjusters;
@Service
@RequiredArgsConstructor
public class AuditHistoryServiceImpl implements AuditHistoryService {

    private final AuditLogRepository auditLogRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;

    /**
     * 转换前端参数为业务参数（核心适配逻辑）
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<AuditHistoryDTO> getAuditHistory(
            String status,
            String auditType,
            String timeRange,
            String auditor,
            Pageable pageable) {

        // 1. 转换筛选条件
        CommentAuditStatus statusEnum = convertStatus(status);
        Boolean isAiAudit = convertAuditType(auditType);
        LocalDateTime[] timeRangeArr = convertTimeRange(timeRange);
        Long auditorId = convertAuditor(auditor); // 支持ID或姓名查询

        // 2. 动态构建查询
        Page<AuditLog> auditLogs = queryAuditLogs(
                statusEnum, isAiAudit, timeRangeArr, auditorId, pageable);

        // 3. 转换为DTO
        List<AuditHistoryDTO> dtoList = auditLogs.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // 4. 封装分页结果（使用工具类适配前端）
        return PageUtils.toPageResult(
                dtoList,
                auditLogs.getTotalElements(),
                pageable.getPageNumber() + 1, // 前端页码从1开始
                pageable.getPageSize()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuditStatisticsDTO getAuditHistoryStatistics() {
        AuditStatisticsDTO stats = new AuditStatisticsDTO();
        LocalDateTime todayStart = LocalDateTime.now()
                .toLocalDate()
                .atStartOfDay();
        LocalDateTime todayEnd = LocalDateTime.now();

        // 总审核记录数
        stats.setTotal(auditLogRepository.count());

        // AI审核 vs 人工审核
        long aiCount = auditLogRepository.countByIsAiAudit(true);
        long humanCount = stats.getTotal() - aiCount;
        stats.setAiAudit(aiCount);
        stats.setHumanAudit(humanCount);
        stats.setAiPercent(calculatePercent(aiCount, stats.getTotal()));
        stats.setHumanPercent(calculatePercent(humanCount, stats.getTotal()));

        // 今日审核总数
        stats.setToday(auditLogRepository.countByAuditTimeBetween(todayStart, todayEnd));

        // 待人工审核数量（状态为PENDING_HUMAN）
        stats.setPendingHuman(auditLogRepository.countByStatus(CommentAuditStatus.PENDING_HUMAN));

        // 今日通过/拒绝数量
        stats.setApprovedToday(auditLogRepository.countByStatusAndAuditTimeBetween(
                CommentAuditStatus.APPROVED, todayStart, todayEnd));
        stats.setRejectedToday(auditLogRepository.countByStatusAndAuditTimeBetween(
                CommentAuditStatus.REJECTED, todayStart, todayEnd));

        // 计算衍生指标
        stats.calculateTotalAudited();
        stats.calculateApprovalRate();

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public void exportAuditHistory(
            String status,
            String auditType,
            String timeRange,
            String auditor,
            OutputStream outputStream) {

        // 1. 转换筛选条件（同查询逻辑）
        CommentAuditStatus statusEnum = convertStatus(status);
        Boolean isAiAudit = convertAuditType(auditType);
        LocalDateTime[] timeRangeArr = convertTimeRange(timeRange);
        Long auditorId = convertAuditor(auditor);

        // 2. 查询所有符合条件的记录（不分页）
        List<AuditLog> auditLogs = queryAllAuditLogs(statusEnum, isAiAudit, timeRangeArr, auditorId);

        // 3. 转换为DTO并导出为Excel（此处仅示意，需结合实际Excel工具实现）
        List<AuditHistoryDTO> dtoList = auditLogs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        exportToExcel(dtoList, outputStream);
    }

    // ------------------------------ 私有工具方法 ------------------------------

    /**
     * 转换AuditLog实体为DTO（关联查询补充数据）
     */
    private AuditHistoryDTO convertToDTO(AuditLog auditLog) {
        AuditHistoryDTO dto = new AuditHistoryDTO();
        dto.setId(auditLog.getId());
        dto.setCommentId(auditLog.getCommentId());
        dto.setStatus(auditLog.getStatus().name());
        dto.setReason(auditLog.getReason());
        dto.setIsAiAudit(auditLog.getIsAiAudit());
        dto.setAuditorId(auditLog.getAuditorId());
        dto.setAuditTime(auditLog.getAuditTime());

        // 补充评论内容、用户信息、文章信息
        Optional<ArticleComment> commentOpt = commentRepository.findById(auditLog.getCommentId());
        if (commentOpt.isPresent()) {
            ArticleComment comment = commentOpt.get();
            dto.setCommentContent(comment.getContent());
            dto.setUserId(comment.getUser().getId());
            dto.setUserName(comment.getUser().getNickname());
            dto.setArticleId(comment.getArticle().getId());
            dto.setArticleTitle(comment.getArticle().getTitle());
        }

        // 补充审核员姓名（AI审核显示"AI系统"）
        if (Boolean.TRUE.equals(auditLog.getIsAiAudit())) {
            dto.setAuditorName("AI系统");
        } else if (auditLog.getAuditorId() != null) {
            adminRepository.findById(auditLog.getAuditorId())
                    .ifPresent(admin -> {
                        dto.setAuditorName(admin.getNickname());
                        // 新增：设置管理员头像 👇
                        dto.setAuditorAvatar(admin.getAvatar());
                    });

        }

        // 转换审核结果（PASS/REJECT/PENDING）
        setAuditResult(dto, auditLog.getStatus());

        return dto;
    }

    /**
     * 转换审核状态为结果文本
     */
    private void setAuditResult(AuditHistoryDTO dto, CommentAuditStatus status) {
        switch (status) {
            case APPROVED:
                dto.setResult("PASS");
                break;
            case REJECTED:
                dto.setResult("REJECT");
                break;
            case PENDING_HUMAN:
            case PENDING:
                dto.setResult("PENDING");
                break;
            default:
                dto.setResult("UNKNOWN");
        }
    }

    /**
     * 动态查询审核日志
     */
    private Page<AuditLog> queryAuditLogs(
            CommentAuditStatus status,
            Boolean isAiAudit,
            LocalDateTime[] timeRange,
            Long auditorId,
            Pageable pageable) {

        LocalDateTime startTime = timeRange != null ? timeRange[0] : null;
        LocalDateTime endTime = timeRange != null ? timeRange[1] : null;

        // 构建查询条件组合
        if (startTime != null && endTime != null) {
            // 有时间范围
            if (status != null && isAiAudit != null && auditorId != null) {
                // 状态 + 审核类型 + 审核员 + 时间范围
                return auditLogRepository.findByStatusAndIsAiAuditAndAuditTimeBetween(status, isAiAudit, startTime, endTime, pageable);
            } else if (status != null && isAiAudit != null) {
                return auditLogRepository.findByStatusAndIsAiAuditAndAuditTimeBetween(status, isAiAudit, startTime, endTime, pageable);
            } else if (status != null && auditorId != null) {
                return auditLogRepository.findByStatusAndAuditorId(status, auditorId, pageable);
            } else if (isAiAudit != null && auditorId != null) {
                return auditLogRepository.findByIsAiAuditAndAuditorId(isAiAudit, auditorId, pageable);
            } else if (status != null) {
                return auditLogRepository.findByStatusAndAuditTimeBetween(status, startTime, endTime, pageable);
            } else if (isAiAudit != null) {
                return auditLogRepository.findByIsAiAuditAndAuditTimeBetween(isAiAudit, startTime, endTime, pageable);
            } else if (auditorId != null) {
                return auditLogRepository.findByAuditorIdAndAuditTimeBetween(auditorId, startTime, endTime, pageable);
            } else {
                return auditLogRepository.findByAuditTimeBetween(startTime, endTime, pageable);
            }
        } else {
            // 无时间范围
            if (status != null && isAiAudit != null && auditorId != null) {
                // 状态 + 审核类型 + 审核员
                return auditLogRepository.findByStatusAndIsAiAudit(status, isAiAudit, pageable);
            } else if (status != null && isAiAudit != null) {
                return auditLogRepository.findByStatusAndIsAiAudit(status, isAiAudit, pageable);
            } else if (status != null && auditorId != null) {
                return auditLogRepository.findByStatusAndAuditorId(status, auditorId, pageable);
            } else if (isAiAudit != null && auditorId != null) {
                return auditLogRepository.findByIsAiAuditAndAuditorId(isAiAudit, auditorId, pageable);
        } else if (status != null) {
            return auditLogRepository.findByStatus(status, pageable);
            } else if (isAiAudit != null) {
                return auditLogRepository.findByIsAiAudit(isAiAudit, pageable);
            } else if (auditorId != null) {
                return auditLogRepository.findByAuditorId(auditorId, pageable);
        } else {
            return auditLogRepository.findAll(pageable);
            }
        }
    }

    /**
     * 查询所有符合条件的审核日志（用于导出）
     */
    private List<AuditLog> queryAllAuditLogs(
            CommentAuditStatus status,
            Boolean isAiAudit,
            LocalDateTime[] timeRange,
            Long auditorId) {
        
        LocalDateTime startTime = timeRange != null ? timeRange[0] : null;
        LocalDateTime endTime = timeRange != null ? timeRange[1] : null;

        // 构建查询条件组合（同分页查询逻辑）
        if (startTime != null && endTime != null) {
            // 有时间范围
            if (status != null && isAiAudit != null && auditorId != null) {
                // 状态 + 审核类型 + 审核员 + 时间范围
                return auditLogRepository.findByStatusAndIsAiAuditAndAuditTimeBetween(status, isAiAudit, startTime, endTime, Pageable.unpaged()).getContent();
            } else if (status != null && isAiAudit != null) {
                return auditLogRepository.findByStatusAndIsAiAuditAndAuditTimeBetween(status, isAiAudit, startTime, endTime, Pageable.unpaged()).getContent();
            } else if (status != null && auditorId != null) {
                return auditLogRepository.findByStatusAndAuditorId(status, auditorId, Pageable.unpaged()).getContent();
            } else if (isAiAudit != null && auditorId != null) {
                return auditLogRepository.findByIsAiAuditAndAuditorId(isAiAudit, auditorId, Pageable.unpaged()).getContent();
            } else if (status != null) {
                return auditLogRepository.findByStatusAndAuditTimeBetween(status, startTime, endTime, Pageable.unpaged()).getContent();
            } else if (isAiAudit != null) {
                return auditLogRepository.findByIsAiAuditAndAuditTimeBetween(isAiAudit, startTime, endTime, Pageable.unpaged()).getContent();
            } else if (auditorId != null) {
                return auditLogRepository.findByAuditorIdAndAuditTimeBetween(auditorId, startTime, endTime, Pageable.unpaged()).getContent();
            } else {
                return auditLogRepository.findByAuditTimeBetween(startTime, endTime, Pageable.unpaged()).getContent();
            }
        } else {
            // 无时间范围
            if (status != null && isAiAudit != null && auditorId != null) {
                // 状态 + 审核类型 + 审核员
                return auditLogRepository.findByStatusAndIsAiAudit(status, isAiAudit, Pageable.unpaged()).getContent();
            } else if (status != null && isAiAudit != null) {
                return auditLogRepository.findByStatusAndIsAiAudit(status, isAiAudit, Pageable.unpaged()).getContent();
            } else if (status != null && auditorId != null) {
                return auditLogRepository.findByStatusAndAuditorId(status, auditorId, Pageable.unpaged()).getContent();
            } else if (isAiAudit != null && auditorId != null) {
                return auditLogRepository.findByIsAiAuditAndAuditorId(isAiAudit, auditorId, Pageable.unpaged()).getContent();
            } else if (status != null) {
                return auditLogRepository.findByStatus(status, Pageable.unpaged()).getContent();
            } else if (isAiAudit != null) {
                return auditLogRepository.findByIsAiAudit(isAiAudit, Pageable.unpaged()).getContent();
            } else if (auditorId != null) {
                return auditLogRepository.findByAuditorId(auditorId, Pageable.unpaged()).getContent();
            } else {
                return auditLogRepository.findAll(Pageable.unpaged()).getContent();
            }
        }
    }

    /**
     * 转换前端状态字符串为枚举
     */
    private CommentAuditStatus convertStatus(String status) {
        if (status == null || status.isEmpty()) {
            return null;
        }
        try {
            return CommentAuditStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            return null; // 无效状态不筛选
        }
    }

    /**
     * 转换前端审核类型（AI/HUMAN）为Boolean
     */
    private Boolean convertAuditType(String auditType) {
        if (auditType == null || auditType.isEmpty()) {
            return null;
        }
        switch (auditType) {
            case "AI":
                return true;
            case "HUMAN":
                return false;
            default:
                return null; // 无效类型不筛选
        }
    }

    /**
     * 转换时间范围为LocalDateTime数组（[start, end]）
     */
    private LocalDateTime[] convertTimeRange(String timeRange) {
        if (timeRange == null || timeRange.isEmpty()) {
            return null;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = null;
        // 当月最后一天的23:59:59（保持不变，逻辑正确）
        LocalDateTime end = now.with(TemporalAdjusters.lastDayOfMonth())
                .withHour(23).withMinute(59).withSecond(59).withNano(0);

        switch (timeRange) {
            case "today":
                // 今天的00:00:00（替换startOfDay()）
                start = now.toLocalDate().atStartOfDay();
                break;
            case "week":
                // 一周前的当天00:00:00（先减一周，再取当天起始）
                start = now.minusWeeks(1).toLocalDate().atStartOfDay();
                break;
            case "month":
                // 当月第一天的00:00:00（先取当月第一天，再取当天起始）
                start = now.with(TemporalAdjusters.firstDayOfMonth())
                        .toLocalDate().atStartOfDay();
                break;
            default:
                return null;
        }
        return new LocalDateTime[]{start, end};
    }


    /**
     * 转换审核员参数（支持ID或姓名）
     */
    private Long convertAuditor(String auditor) {
        if (auditor == null || auditor.isEmpty()) {
            return null;
        }
        // 优先按ID查询
        try {
            return Long.parseLong(auditor);
        } catch (NumberFormatException e) {
            // 按姓名查询（假设UserRepository有findByNickname方法）
            List<User> users = userRepository.findByNicknameContaining(auditor);
            return users.size() == 1 ? users.get(0).getId() : null;
        }
    }

    /**
     * 计算百分比
     */
    private Double calculatePercent(long part, long total) {
        if (total == 0) {
            return 0.0;
        }
        return Math.round(((double) part / total) * 10000) / 100.0; // 保留两位小数
    }

    /**
     * 导出为Excel（需结合EasyExcel或POI实现）
     */
    private void exportToExcel(List<AuditHistoryDTO> data, OutputStream outputStream) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("审核历史");

        // 创建样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        CellStyle dateStyle = createDateStyle(workbook);

        // 设置列宽
        sheet.setColumnWidth(0, 8 * 256);   // ID
        sheet.setColumnWidth(1, 12 * 256);  // 评论ID
        sheet.setColumnWidth(2, 40 * 256);  // 评论内容
        sheet.setColumnWidth(3, 12 * 256);  // 用户ID
        sheet.setColumnWidth(4, 15 * 256);  // 用户昵称
        sheet.setColumnWidth(5, 12 * 256);  // 文章ID
        sheet.setColumnWidth(6, 30 * 256);  // 文章标题
        sheet.setColumnWidth(7, 12 * 256);  // 审核状态
        sheet.setColumnWidth(8, 12 * 256);  // 审核结果
        sheet.setColumnWidth(9, 25 * 256);  // 审核理由
        sheet.setColumnWidth(10, 12 * 256); // 是否AI审核
        sheet.setColumnWidth(11, 12 * 256); // 审核员ID
        sheet.setColumnWidth(12, 20 * 256); // 审核时间
        sheet.setColumnWidth(13, 15 * 256); // 审核员昵称
        sheet.setColumnWidth(14, 20 * 256); // 审核员头像

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {
            "ID", "评论ID", "评论内容", "用户ID", "用户昵称", "文章ID", "文章标题",
            "审核状态", "审核结果", "审核理由", "是否AI审核", "审核员ID", "审核时间", "审核员昵称", "审核员头像"
        };

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 填充数据
        int rowNum = 1;
        for (AuditHistoryDTO dto : data) {
            Row row = sheet.createRow(rowNum++);
            
            // ID
            createCell(row, 0, dto.getId(), dataStyle);
            
            // 评论ID
            createCell(row, 1, dto.getCommentId(), dataStyle);
            
            // 评论内容
            createCell(row, 2, dto.getCommentContent(), dataStyle);
            
            // 用户ID
            createCell(row, 3, dto.getUserId(), dataStyle);
            
            // 用户昵称
            createCell(row, 4, dto.getUserName(), dataStyle);
            
            // 文章ID
            createCell(row, 5, dto.getArticleId(), dataStyle);
            
            // 文章标题
            createCell(row, 6, dto.getArticleTitle(), dataStyle);
            
            // 审核状态
            createCell(row, 7, dto.getStatus(), dataStyle);
            
            // 审核结果
            createCell(row, 8, dto.getResult(), dataStyle);
            
            // 审核理由
            createCell(row, 9, dto.getReason(), dataStyle);
            
            // 是否AI审核
            createCell(row, 10, dto.getIsAiAudit() ? "是" : "否", dataStyle);
            
            // 审核员ID
            createCell(row, 11, dto.getAuditorId(), dataStyle);
            
            // 审核时间
            Cell dateCell = row.createCell(12);
            dateCell.setCellValue(dto.getAuditTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            dateCell.setCellStyle(dateStyle);
            
            // 审核员昵称
            createCell(row, 13, dto.getAuditorName(), dataStyle);
            
            // 审核员头像
            createCell(row, 14, dto.getAuditorAvatar(), dataStyle);
        }

        try {
            workbook.write(outputStream);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                outputStream.close();
                workbook.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 创建表头样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        font.setColor(IndexedColors.WHITE.getIndex());
        
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        
        return style;
    }

    /**
     * 创建数据样式
     */
    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        
        font.setFontHeightInPoints((short) 11);
        font.setColor(IndexedColors.BLACK.getIndex());
        
        style.setFont(font);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        
        return style;
    }

    /**
     * 创建日期样式
     */
    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat("yyyy-mm-dd hh:mm:ss"));
        return style;
    }

    /**
     * 创建单元格
     */
    private void createCell(Row row, int colIndex, Object value, CellStyle style) {
        Cell cell = row.createCell(colIndex);
        if (value != null) {
            if (value instanceof Number) {
                cell.setCellValue(((Number) value).doubleValue());
            } else {
                cell.setCellValue(value.toString());
            }
        }
        cell.setCellStyle(style);
    }

    /**
     * 删除单个审核记录
     */
    @Override
    @Transactional
    public void deleteAuditLog(Long id) {
        if (!auditLogRepository.existsById(id)) {
            throw new RuntimeException("审核记录不存在，ID: " + id);
        }
        auditLogRepository.deleteById(id);
    }

    /**
     * 批量删除审核记录
     */
    @Override
    @Transactional
    public void deleteAuditLogs(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new RuntimeException("删除ID列表不能为空");
        }
        
        // 检查所有ID是否存在
        List<Long> existingIds = auditLogRepository.findAllById(ids)
                .stream()
                .map(AuditLog::getId)
                .collect(Collectors.toList());
        
        if (existingIds.size() != ids.size()) {
            List<Long> notFoundIds = ids.stream()
                    .filter(id -> !existingIds.contains(id))
                    .collect(Collectors.toList());
            throw new RuntimeException("部分审核记录不存在，ID: " + notFoundIds);
        }
        
        auditLogRepository.deleteAllById(ids);
    }
}
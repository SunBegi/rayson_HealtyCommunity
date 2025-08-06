package com.health.utils;


import com.health.common.PageResult;
import com.health.dto.audit.ArticleCommentAuditDTO;
import com.health.entity.ArticleComment;
import com.health.enums.CommentAuditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public class PageUtils {
    public static <T> PageResult<T> toPageResult(Page<T> page, int pageNum) {
        return new PageResult<>(
            page.getContent(),
            page.getTotalElements(),
            pageNum,
            page.getSize(),
            page.getTotalPages()
        );
    }

    // 新增重载方法（适配手动计算分页）
    public static <T> PageResult<T> toPageResult(List<T> content, long totalElements, int pageNum, int pageSize) {
        int totalPages = (int) Math.ceil((double) totalElements / pageSize);
        return new PageResult<>(content, totalElements, pageNum, pageSize, totalPages);
    }



}


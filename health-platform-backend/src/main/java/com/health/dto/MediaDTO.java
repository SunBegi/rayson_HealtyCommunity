package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: MediaDTO
 * @Description: 媒体数据传输
 * @Date: 2025-03-27 15:29
 * @Version: 1.0*/

@Data
public class MediaDTO {
    private Long id;
    private String type;
    private String url;

    public MediaDTO(Long id, String type, String url) {
        this.id = id;
        this.type = type;
        this.url = url;
    }
    public MediaDTO() {
        this.id = id;
        this.type = type;
        this.url = url;
    }
}

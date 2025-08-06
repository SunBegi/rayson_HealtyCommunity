package com.health.dto;

import lombok.Data;

@Data
public class TagDTO {
    private Long id;
    private String name;
    private Integer articleCount;
    
    public TagDTO() {}
    
    public TagDTO(Long id, String name, Integer articleCount) {
        this.id = id;
        this.name = name;
        this.articleCount = articleCount;
    }
}
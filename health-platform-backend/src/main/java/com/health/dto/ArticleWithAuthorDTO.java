package com.health.dto;

import lombok.Data;

@Data
public class ArticleWithAuthorDTO {
    private Long id;
    private String title;
    private Long authorId;
    private String authorNickname;
    
    public ArticleWithAuthorDTO() {}
    
    public ArticleWithAuthorDTO(Long id, String title, Long authorId, String authorNickname) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
        this.authorNickname = authorNickname;
    }
}
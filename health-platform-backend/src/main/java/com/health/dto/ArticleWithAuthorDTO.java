package com.health.dto;

public
record ArticleWithAuthorDTO(
    Long id,
    String title,
    Long authorId,
    String authorNickname
) {}
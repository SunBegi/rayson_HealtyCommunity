package com.health.repository;


import com.health.entity.ArticleComment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<ArticleComment, Long> {
}

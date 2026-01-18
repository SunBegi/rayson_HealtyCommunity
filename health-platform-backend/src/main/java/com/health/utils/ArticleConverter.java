package com.health.utils;

import com.health.dto.ArticleDTO;
import com.health.dto.AuthorDTO;
import com.health.dto.MediaDTO;
import com.health.entity.Articles;
import com.health.entity.Tags;
import com.health.entity.User;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: 黄日盛
 * @ClassName: ArticleConverter
 * @Description: DTO数据转换工具类
 * @Date: 2025-04-03 08:37
 * @Version: 1.0
 */

public class ArticleConverter {
    public static ArticleDTO toDTO(Articles article) {
        ArticleDTO dto = new ArticleDTO();
        // 基础字段
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setContent(article.getContent());
        dto.setCoverImage(article.getCoverImage());
        dto.setLikeCount(article.getLikeCount());
        dto.setCommentCount(article.getCommentCount());
        dto.setViewCount(article.getViewCount());
        dto.setCollection(article.getCollection());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());

        // 转换标签
        if (article.getTags() != null) {
            List<String> tagNames = article.getTags().stream()
                    .map(Tags::getName)
                    .collect(Collectors.toList());
            dto.setTags(tagNames);
        }

        // 转换媒体资源
        if (article.getMedia() != null) {
            List<MediaDTO> mediaList = article.getMedia().stream()
                    .map(m -> new MediaDTO(
                            m.getId().longValue(),
                            m.getType().name(),
                            m.getUrl()
                    ))
                    .collect(Collectors.toList());
            dto.setMedia(mediaList);
        }

        // 转换作者信息
        if (article.getAuthor() != null) {
            User author = article.getAuthor();
            AuthorDTO authorDTO = new AuthorDTO();
            authorDTO.setId(author.getId());
            authorDTO.setNickname(author.getNickname());
            authorDTO.setAvatar(author.getAvatar());
            authorDTO.setCover(author.getCover()); // 添加封面字段
            authorDTO.setBio(author.getBio()); // 添加简介字段
            // 映射粉丝数/关注数，确保前端能拿到最新粉丝数
            authorDTO.setFollowerCount(author.getFollowerCount());
            authorDTO.setFollowingCount(author.getFollowingCount());
            authorDTO.setIpAddress(author.getIpAddress()); // 添加IP地址字段
            dto.setAuthor(authorDTO);
        }

        return dto;
    }
}

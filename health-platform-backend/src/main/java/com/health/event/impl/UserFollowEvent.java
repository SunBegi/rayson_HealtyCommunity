package com.health.event.impl;

import com.health.event.base.BaseEvent;
import com.health.enums.EventType;
import lombok.Getter;

/**
 * 文章关注事件
 */
@Getter
public class UserFollowEvent extends BaseEvent {
    public UserFollowEvent(Long followerId, Long followingId) {
        super(followingId, followerId, EventType.FOLLOW.name()); // articleId 位置存放被关注者ID
    }
}

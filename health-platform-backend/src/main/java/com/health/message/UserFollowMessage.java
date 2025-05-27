package com.health.message;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 关注消息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserFollowMessage  {
    private Long followerId;
    private Long followingId;
    private Boolean isFollow;
}

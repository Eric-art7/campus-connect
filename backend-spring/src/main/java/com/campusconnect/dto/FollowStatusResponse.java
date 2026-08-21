package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FollowStatusResponse {
    private boolean following;
    private long followerCount;
    private long followingCount;
}

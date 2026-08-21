package com.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class UserPublicProfile {
    private UUID id;
    private String fullName;
    private boolean following;
    private long followerCount;
}

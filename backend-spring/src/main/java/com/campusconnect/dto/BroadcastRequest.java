package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BroadcastRequest {
    private String title; // optional, e.g. "Campus closure"
    @NotBlank
    private String message;
}

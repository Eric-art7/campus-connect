package com.campusconnect.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile {

    @Id
    private UUID userId; // shared PK with User

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    private String avatarUrl;
    private String bio;
    private String department;
    private String year;
    private String interests;
}

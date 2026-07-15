package com.ute.kyntra.dto.response;

import com.ute.kyntra.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserInfoResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
    private LocalDate dob;
    private Gender gender;
    private String avatarUrl;
    private String coverUrl;
    private String bio;
    private LocalDateTime createdAt;
    private String accessToken;
    private String refreshToken;
}

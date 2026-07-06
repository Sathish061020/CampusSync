package com.anurag.campussync.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String token;
    private String refreshToken;
    private String type;
    private Long id;
    private String name;
    private String email;
    private String role;
    private Boolean isApproved;
    private String profilePhoto;

    public static AuthResponse of(String token, String refreshToken, Long id,
                                   String name, String email, String role,
                                   Boolean isApproved, String profilePhoto) {
        return AuthResponse.builder()
            .token(token)
            .refreshToken(refreshToken)
            .type("Bearer")
            .id(id)
            .name(name)
            .email(email)
            .role(role)
            .isApproved(isApproved)
            .profilePhoto(profilePhoto)
            .build();
    }
}
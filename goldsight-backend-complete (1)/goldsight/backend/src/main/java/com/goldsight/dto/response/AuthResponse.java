package com.goldsight.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.goldsight.model.User;
import lombok.Builder;
import lombok.Data;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long   expiresIn;      // seconds
    private UserInfo user;

    @Data
    @Builder
    public static class UserInfo {
        private UUID         id;
        private String       email;
        private String       firstName;
        private String       lastName;
        private String       organisation;
        private Set<User.Role> roles;
    }
}

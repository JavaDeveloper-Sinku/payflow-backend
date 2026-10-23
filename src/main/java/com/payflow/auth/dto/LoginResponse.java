
package com.payflow.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private Long userId;
    private String name;
    private String email;

    private Long companyId;
    private String companyName;

    private String role;

    private String accessToken;
    private String tokenType;
}

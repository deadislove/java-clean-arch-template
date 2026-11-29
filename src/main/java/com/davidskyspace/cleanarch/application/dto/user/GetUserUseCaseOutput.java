package com.davidskyspace.cleanarch.application.dto.user;

import com.davidskyspace.cleanarch.domain.entity.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserUseCaseOutput {
    private Long id;
    private String username;
    private String email;

    public static GetUserUseCaseOutput fromDomain(User user) {
        return GetUserUseCaseOutput.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }
}

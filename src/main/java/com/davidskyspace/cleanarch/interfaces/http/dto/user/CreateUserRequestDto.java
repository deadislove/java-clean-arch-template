package com.davidskyspace.cleanarch.interfaces.http.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequestDto {

    @NotBlank
    private String username;

    @NotBlank
    @Email
    private String email;
}

package com.example.UserAuthenticationService.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class SignupRequestDto {
    private String email;
    private String password;

}

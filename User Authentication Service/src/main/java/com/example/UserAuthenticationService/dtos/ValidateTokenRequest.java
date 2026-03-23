package com.example.UserAuthenticationService.dtos;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidateTokenRequest {
    Long userId;
    String token;
}

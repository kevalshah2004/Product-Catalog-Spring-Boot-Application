package com.example.UserAuthenticationService.services;

import com.example.UserAuthenticationService.dtos.LoginRequestDto;
import com.example.UserAuthenticationService.dtos.SignupRequestDto;
import com.example.UserAuthenticationService.models.User;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;

public interface IAuthService {
    User signup(String email, String password);
    Pair<User, MultiValueMap<String, String>> login(String email, String password);

    public Boolean validateToken(Long userId, String token);

}

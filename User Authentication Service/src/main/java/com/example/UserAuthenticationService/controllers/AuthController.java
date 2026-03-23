package com.example.UserAuthenticationService.controllers;

import com.example.UserAuthenticationService.dtos.LoginRequestDto;
import com.example.UserAuthenticationService.dtos.SignupRequestDto;
import com.example.UserAuthenticationService.dtos.UserDto;
import com.example.UserAuthenticationService.dtos.ValidateTokenRequest;
import com.example.UserAuthenticationService.exceptions.UserAlreadyExistsException;
import com.example.UserAuthenticationService.exceptions.UserDoesNotExistException;
import com.example.UserAuthenticationService.models.User;
import com.example.UserAuthenticationService.services.AuthService;
import com.example.UserAuthenticationService.services.IAuthService;
import org.antlr.v4.runtime.misc.Pair;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private IAuthService iAuthService;

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public UserDto signup(@RequestBody SignupRequestDto signupRequestDto){
        try{
            User user = iAuthService.signup(signupRequestDto.getEmail(), signupRequestDto.getPassword());
            return from(user);
        }
        catch(UserAlreadyExistsException e){
            throw e;
        }
    }

    @PostMapping("/validateToken")
    public Boolean validateToken(@RequestBody ValidateTokenRequest validateTokenRequest){
        return authService.validateToken(validateTokenRequest.getUserId(), validateTokenRequest.getToken());
    }

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        Pair<User, MultiValueMap<String,String>> response = authService.login(loginRequestDto.getEmail(),loginRequestDto.getPassword());
        UserDto user = from(response.a);
        return new ResponseEntity<>(user,response.b, HttpStatusCode.valueOf(200));

    }

    public UserDto from(User user){
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setEmail(user.getEmail());
//        userDto.setRoles(user.getRoles());
        return userDto;
    }

}

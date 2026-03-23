package com.example.UserAuthenticationService.dtos;


import com.example.UserAuthenticationService.models.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserDto {
    private Long id;
    String email;
//    private List<Role> roles;
}

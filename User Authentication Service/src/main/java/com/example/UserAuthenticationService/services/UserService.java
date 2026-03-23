package com.example.UserAuthenticationService.services;

import com.example.UserAuthenticationService.models.User;
import com.example.UserAuthenticationService.repos.UserRepo;
import com.netflix.discovery.converters.Auto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    public User getUserDetails(Long userId) {
        Optional<User> userOptional = userRepo.findById(userId);
        if(userOptional.isEmpty())  {return null;}
        return userOptional.get();

    }
}

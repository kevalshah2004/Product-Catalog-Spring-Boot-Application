package com.example.UserAuthenticationService.repos;

import com.example.UserAuthenticationService.models.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class UserRepoTest {


    @Autowired
    private UserRepo userRepo;

    @Test
    public void addUsers(){
        User user = new User();
        user.setEmail("keval");
        user.setPassword("12345");
        user.setId(1L);
        userRepo.save(user);
    }

}
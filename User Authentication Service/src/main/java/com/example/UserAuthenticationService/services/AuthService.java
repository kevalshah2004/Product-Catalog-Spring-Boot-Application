package com.example.UserAuthenticationService.services;

import com.example.UserAuthenticationService.client.KafkaProducerClient;
import com.example.UserAuthenticationService.dtos.EmailDto;
import com.example.UserAuthenticationService.exceptions.IncorrectPasswordException;
import com.example.UserAuthenticationService.exceptions.UserAlreadyExistsException;
import com.example.UserAuthenticationService.exceptions.UserDoesNotExistException;
import com.example.UserAuthenticationService.models.State;
import com.example.UserAuthenticationService.models.User;
import com.example.UserAuthenticationService.models.UserSession;
import com.example.UserAuthenticationService.repos.SessionRepo;
import com.example.UserAuthenticationService.repos.UserRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.antlr.v4.runtime.misc.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import org.springframework.http.HttpHeaders;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class AuthService implements IAuthService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private SessionRepo sessionRepo;

    @Autowired
    private SecretKey secretKey;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public User signup(String email, String password) {
        Optional<User>  optionalUser = userRepo.findByEmail(email);
        if(optionalUser.isPresent()) {
            throw new UserAlreadyExistsException("Please try with different email !!");
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(bCryptPasswordEncoder.encode(password));
        userRepo.save(user);

        //Send an email to this registered address
        try {
            EmailDto emailDto = new EmailDto();
            emailDto.setTo(email);
            emailDto.setFrom("kevalshah0465@gmail.com");
            emailDto.setSubject("Hey Honey");
            emailDto.setBody("Hey honey! Please let go! Be mad at me but please now talk to me! It's so dull without you frr. Please talk again, miss you \uD83D\uDC96\uD83D\uDC96\uD83D\uDC93\uD83D\uDC93");
            kafkaProducerClient.sendMessage("new_user", objectMapper.writeValueAsString(emailDto));
        }catch (JsonProcessingException exception) {
            throw new RuntimeException(exception.getMessage());
        }

        return user;
    }

    @Override
    public Pair<User, MultiValueMap<String, String>> login(String email, String password) {
        Optional<User> userOptional = userRepo.findByEmail(email);
        if(userOptional.isEmpty()){
            throw new UserDoesNotExistException("User does not exist");
        }

        if(!bCryptPasswordEncoder.matches(password, userOptional.get().getPassword())){
            throw new IncorrectPasswordException("Incorrect password");
        }

//        String message = "{\n" +
//                "   \"email\" : \"keval@gmail.com\", \n" +
//                "   \"roles\" : [\n" +
//                "       \"instructor\", \n" +
//                "       \"ta\"\n" +
//                "   ],\n" +
//                "   \"expirationDate\":\"2ndApril2026\"\n" +
//                "}";

//        byte[] content = message.getBytes(StandardCharsets.UTF_8);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userOptional.get().getId());
        claims.put("permissions", userOptional.get().getRoles());
        Long currentTimeMillis = System.currentTimeMillis();
        claims.put("iat", currentTimeMillis);
        claims.put("exp", currentTimeMillis + 8640000);
        claims.put("issuer", "oracle");


        String token = Jwts.builder().claims(claims).signWith(secretKey).compact();

        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add(HttpHeaders.SET_COOKIE, token);

        UserSession userSession = new UserSession();
        userSession.setToken(token);
        userSession.setUser(userOptional.get());
        userSession.setState(State.ACTIVE);
        sessionRepo.save(userSession);

        return new Pair<>(userOptional.get(), headers);
    }

    public Boolean validateToken(Long userId, String token) {
        Optional<UserSession> optionalUserSession =  sessionRepo.findByTokenAndUser_Id(token, userId);
        if(optionalUserSession.isEmpty()){
            return false;
        }
        UserSession userSession = optionalUserSession.get();

        String persistedToken = userSession.getToken();

        JwtParser jwtParser = Jwts.parser().verifyWith(secretKey).build();
        Claims claims = jwtParser.parseSignedClaims(persistedToken).getPayload();
        Long expiryStoredInToken = (Long)claims.get("exp");
        Long currentTime =System.currentTimeMillis();

        System.out.println(expiryStoredInToken);
        System.out.println(currentTime);

        if(currentTime > expiryStoredInToken) {
            userSession.setState(State.INACTIVE);
            sessionRepo.save(userSession);
            return false;
        }

        return true;
    }
}

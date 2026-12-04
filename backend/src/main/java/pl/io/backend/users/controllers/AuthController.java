package pl.io.backend.users.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import pl.io.backend.users.dto.auth.LoginRequest;
import pl.io.backend.users.dto.auth.SignUpRequest;
import pl.io.backend.users.dto.users.UserResponse;
import pl.io.backend.users.mappers.dto.UserMapper;
import pl.io.backend.users.models.User;
import pl.io.backend.users.services.AuthorizationService;

import java.net.URI;

@RestController
@RequestMapping("/auth")

public class AuthController {

    @Autowired
    AuthenticationManager authManager;

    @Autowired
    AuthorizationService authorizationService;


    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid LoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(body.username, body.password));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);

        return ResponseEntity.ok("OK");
    }

    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signUp(@RequestBody @Valid SignUpRequest signUpRequest) {

        UserResponse userResponse = UserMapper.toDTO(authorizationService.signup(signUpRequest));

        return ResponseEntity.created(URI.create("/rents/" + userResponse.id)).body(userResponse);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal User user) {
        return UserMapper.toDTO(user);
    }
}


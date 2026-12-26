package com.example.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    record SignupRequest(@NotBlank String name,
                         @NotBlank @Email String email,
                         @NotNull @Size(min = 8, max = 64) String password) {}

    record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    AuthController(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @PostMapping("/auth/signup")
    ResponseEntity<?> signup(@Valid @RequestBody SignupRequest req) {
        String email = req.email().toLowerCase();
        if (users.existsByEmail(email)) return emailTaken();
        try {
            users.save(new User(req.name(), email, passwords.encode(req.password())));
        } catch (DataIntegrityViolationException e) {
            return emailTaken(); // two signups at the same moment
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Account created"));
    }

    @PostMapping("/auth/login")
    ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User user = users.findByEmail(req.email().toLowerCase()).orElse(null);
        if (user == null || !passwords.matches(req.password(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Wrong email or password"));
        }
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getEmail())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .build();
        String token = jwt.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return ResponseEntity.ok(Map.of("token", token));
    }

    @GetMapping("/me")
    Map<String, String> me(@AuthenticationPrincipal Jwt principal) {
        User user = users.findByEmail(principal.getSubject()).orElseThrow();
        return Map.of("name", user.getName(), "email", user.getEmail());
    }

    private ResponseEntity<?> emailTaken() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Email already registered"));
    }
}
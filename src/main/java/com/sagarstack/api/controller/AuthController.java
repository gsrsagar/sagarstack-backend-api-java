package com.sagarstack.api.controller;

import com.sagarstack.api.model.Models.UserEntity;
import com.sagarstack.api.repository.Repositories.UserRepo;
import com.sagarstack.api.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    public record RegisterReq(String email, String password, String fullName, String role) {}
    public record LoginReq(String email, String password) {}
    public record RefreshReq(String refreshToken) {}

    private final UserRepo userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UserRepo userRepo, PasswordEncoder encoder, JwtService jwt) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterReq req) {
        if (userRepo.existsByEmail(req.email())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Email already registered."));
        }
        var user = new UserEntity();
        user.email = req.email();
        user.passwordHash = encoder.encode(req.password());
        user.fullName = req.fullName();
        user.role = (req.role() != null && !req.role().isBlank()) ? req.role().toUpperCase() : "STUDENT";
        user.refreshToken = jwt.generateRefreshToken();
        user.refreshTokenExpiry = Instant.now().plus(7, ChronoUnit.DAYS);
        userRepo.save(user);

        String accessToken = jwt.generateAccessToken(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", user.id, "email", user.email, "fullName", user.fullName,
                "role", user.role, "accessToken", accessToken, "refreshToken", user.refreshToken
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        var user = userRepo.findByEmail(req.email()).orElse(null);
        if (user == null || !encoder.matches(req.password(), user.passwordHash)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid credentials."));
        }
        user.refreshToken = jwt.generateRefreshToken();
        user.refreshTokenExpiry = Instant.now().plus(7, ChronoUnit.DAYS);
        userRepo.save(user);

        String accessToken = jwt.generateAccessToken(user);
        return ResponseEntity.ok(Map.of(
                "id", user.id, "email", user.email, "fullName", user.fullName,
                "role", user.role, "accessToken", accessToken, "refreshToken", user.refreshToken
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody RefreshReq req) {
        var user = userRepo.findByRefreshToken(req.refreshToken()).orElse(null);
        if (user == null || user.refreshTokenExpiry == null || user.refreshTokenExpiry.isBefore(Instant.now())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid or expired refresh token."));
        }
        user.refreshToken = jwt.generateRefreshToken();
        user.refreshTokenExpiry = Instant.now().plus(7, ChronoUnit.DAYS);
        userRepo.save(user);
        return ResponseEntity.ok(Map.of("accessToken", jwt.generateAccessToken(user), "refreshToken", user.refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody RefreshReq req) {
        userRepo.findByRefreshToken(req.refreshToken()).ifPresent(u -> {
            u.refreshToken = null;
            u.refreshTokenExpiry = null;
            userRepo.save(u);
        });
        return ResponseEntity.ok(Map.of("message", "Logged out."));
    }
}

package com.qaplatform.aiscenario.presentation.rest.controller;

import com.qaplatform.aiscenario.domain.model.AppUser;
import com.qaplatform.aiscenario.domain.model.AuthProviderType;
import com.qaplatform.aiscenario.domain.port.in.AuthenticateUserUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticateUserUseCase authenticateUserUseCase;

    public AuthController(AuthenticateUserUseCase authenticateUserUseCase) {
        this.authenticateUserUseCase = authenticateUserUseCase;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AppUser user = authenticateUserUseCase.login(request.email(), request.password());
        return ResponseEntity.ok(AuthResponse.fromDomain(user));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AppUser user = authenticateUserUseCase.register(
                request.email(),
                request.password(),
                request.fullName(),
                request.countryCode(),
                request.preferredCurrency());
        return ResponseEntity.ok(AuthResponse.fromDomain(user));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleSignIn(@RequestBody GoogleSignInRequest request) {
        AppUser user = authenticateUserUseCase.loginWithGoogle(
                request.idToken(),
                request.fallbackEmail(),
                request.fallbackName(),
                request.countryCode(),
                request.preferredCurrency());
        return ResponseEntity.ok(AuthResponse.fromDomain(user));
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank String password,
            @NotBlank String fullName,
            String countryCode,
            String preferredCurrency) {}

    public record GoogleSignInRequest(
            String idToken,
            String fallbackEmail,
            String fallbackName,
            String countryCode,
            String preferredCurrency) {}

    public record AuthResponse(
            UUID id,
            String userId,
            String email,
            String fullName,
            AuthProviderType authProvider,
            String countryCode,
            String preferredCurrency) {

        public static AuthResponse fromDomain(AppUser u) {
            return new AuthResponse(
                    u.id(),
                    u.id().toString(),
                    u.email(),
                    u.fullName(),
                    u.authProvider(),
                    u.countryCode(),
                    u.preferredCurrency());
        }
    }
}

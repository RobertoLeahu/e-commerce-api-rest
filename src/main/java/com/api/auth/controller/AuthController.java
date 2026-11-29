package com.api.auth.controller;

import com.api.auth.dto.AuthResponseDTO;
import com.api.auth.dto.LoginRequestDTO;
import com.api.auth.dto.RegisterRequestDTO;
import com.api.auth.dto.RegisterResponseDTO;
import com.api.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDTO> resgister(@Valid @RequestBody RegisterRequestDTO request) {
        RegisterResponseDTO response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/activateAccount")
    public ResponseEntity<String> activateAccount(@RequestParam("token") String token) {
        String response = authService.activateAccount(token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler({BadCredentialsException.class, DisabledException.class})
    public ResponseEntity<String> handleAuthErrors(Exception e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Detalle del error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
    }
}

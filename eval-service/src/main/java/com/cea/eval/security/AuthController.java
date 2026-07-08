package com.cea.eval.security;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Autenticação de operadores do console de avaliação")
public class AuthController {

    private final JwtService jwtService;
    private final String opsUsername;
    private final String opsPassword;

    public AuthController(
            JwtService jwtService,
            @Value("${eval.security.ops-username}") String opsUsername,
            @Value("${eval.security.ops-password}") String opsPassword) {
        this.jwtService = jwtService;
        this.opsUsername = opsUsername;
        this.opsPassword = opsPassword;
    }

    public record LoginRequest(String username, String password) {
    }

    @PostMapping("/login")
    @Operation(summary = "Login de operador — retorna um JWT para uso nos endpoints de eval/custo")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (opsUsername.equals(request.username()) && opsPassword.equals(request.password())) {
            return ResponseEntity.ok(Map.of("token", jwtService.generateToken(request.username())));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Credenciais inválidas"));
    }
}

package com.encodev.reservaswavu.usuario;

import com.encodev.reservaswavu.shared.security.JwtService;
import com.encodev.reservaswavu.usuario.dto.LoginRequest;
import com.encodev.reservaswavu.usuario.dto.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        // Esto dispara todo el proceso: busca al usuario (via UsuarioDetailsService),
        // compara el password (via PasswordEncoder) — si algo falla, lanza una excepción
        // automáticamente, antes de que sigamos con el código de abajo.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(); // ya sabemos que existe, authenticate() no habria pasado si no

        String token = jwtService.generarToken(usuario);

        LoginResponse response = new LoginResponse(
                token,
                usuario.getEmail(),
                usuario.getRol().name()
        );

        return ResponseEntity.ok(response);
    }
}

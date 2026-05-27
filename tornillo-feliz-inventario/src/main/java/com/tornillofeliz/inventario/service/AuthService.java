package com.tornillofeliz.inventario.service;

import com.tornillofeliz.inventario.domain.entity.Usuario;
import com.tornillofeliz.inventario.dto.auth.AuthResponse;
import com.tornillofeliz.inventario.dto.auth.LoginRequest;
import com.tornillofeliz.inventario.dto.auth.RegisterRequest;
import com.tornillofeliz.inventario.exception.ApiException;
import com.tornillofeliz.inventario.repository.UsuarioRepository;
import com.tornillofeliz.inventario.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre());
        usuario.setEmail(request.email());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRole(request.role());
        usuario.setActivo(true);

        Usuario saved = usuarioRepository.save(usuario);
        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), saved.getNombre(), saved.getEmail(), saved.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
        String token = jwtService.generateToken(usuario);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), usuario.getNombre(), usuario.getEmail(), usuario.getRole());
    }
}

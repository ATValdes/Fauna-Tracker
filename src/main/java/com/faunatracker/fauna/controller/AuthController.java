package com.faunatracker.fauna.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.faunatracker.fauna.dto.AuthRequestDTO;
import com.faunatracker.fauna.dto.AuthResponseDTO;
import com.faunatracker.fauna.security.JwtTokenProvider;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public AuthResponseDTO authenticateUser(@RequestBody AuthRequestDTO loginRequest) {
        // Crear el token con las credenciales
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(),
                loginRequest.getPassword()
            )
        );

        //Establecer autenticacion en el contexto de Spring
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //Obtener roles
        List<String> roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());
            
        //Generar token JWT
        String token = jwtTokenProvider.createToken(authentication.getName(), roles);

        // Devolver token al frontend
        return new AuthResponseDTO(token);
    }
}
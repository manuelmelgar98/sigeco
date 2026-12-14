package com.andina.sigeco.controller;

import com.andina.sigeco.config.JwtUtil;
import com.andina.sigeco.dto.LoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsuario(), request.getPassword()));
            Map<String, String> resp = new HashMap<>();
            resp.put("token", jwtUtil.generarToken(auth.getName()));
            resp.put("usuario", auth.getName());
            return ResponseEntity.ok(resp);
        } catch (AuthenticationException e) {
            return new ResponseEntity<>("Usuario o password incorrectos", HttpStatus.UNAUTHORIZED);
        }
    }
}

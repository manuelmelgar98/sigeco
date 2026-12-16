package com.andina.sigeco.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    /** HS256 requiere una llave de al menos 256 bits (32 bytes). */
    static final int LONGITUD_MINIMA_LLAVE_BYTES = 32;

    private final byte[] llave;
    private final long expiracionMs;

    public JwtUtil(@Value("${sigeco.jwt.secret:}") String secreto,
                   @Value("${sigeco.jwt.expiracion-minutos:30}") long expiracionMinutos) {
        if (!StringUtils.hasText(secreto)) {
            throw new IllegalStateException("Falta la llave de firma de JWT: define la variable de entorno "
                    + "SIGECO_JWT_SECRET (al menos " + LONGITUD_MINIMA_LLAVE_BYTES + " caracteres) "
                    + "o arranca con el perfil 'local' para desarrollo.");
        }
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < LONGITUD_MINIMA_LLAVE_BYTES) {
            throw new IllegalStateException("La llave de SIGECO_JWT_SECRET es demasiado corta para HS256: "
                    + "tiene " + bytes.length + " bytes y se requieren al menos " + LONGITUD_MINIMA_LLAVE_BYTES + ".");
        }
        if (expiracionMinutos <= 0) {
            throw new IllegalStateException("sigeco.jwt.expiracion-minutos debe ser mayor que 0.");
        }
        this.llave = bytes;
        this.expiracionMs = expiracionMinutos * 60 * 1000;
    }

    public String generarToken(String usuario) {
        return Jwts.builder()
                .setSubject(usuario)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiracionMs))
                .signWith(SignatureAlgorithm.HS256, llave)
                .compact();
    }

    public String obtenerUsuario(String token) {
        Claims claims = Jwts.parser().setSigningKey(llave).parseClaimsJws(token).getBody();
        return claims.getSubject();
    }
}

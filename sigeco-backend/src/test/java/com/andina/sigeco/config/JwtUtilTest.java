package com.andina.sigeco.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private static final String LLAVE = "llave-de-pruebas-unitarias-de-sigeco-0123456789";

    @Test
    void generarToken_yObtenerUsuario_devuelveElMismoUsuario() {
        JwtUtil jwtUtil = new JwtUtil(LLAVE, 30);

        String token = jwtUtil.generarToken("admin");

        assertThat(jwtUtil.obtenerUsuario(token)).isEqualTo("admin");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructor_sinLlave_fallaConMensajeClaro(String llave) {
        assertThatThrownBy(() -> new JwtUtil(llave, 30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SIGECO_JWT_SECRET");
    }

    @Test
    void constructor_llaveMenorA32Bytes_falla() {
        String llaveCorta = "andina2019secret"; // la llave que estaba escrita en el código

        assertThatThrownBy(() -> new JwtUtil(llaveCorta, 30))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("demasiado corta");
    }

    @Test
    void constructor_expiracionNoPositiva_falla() {
        assertThatThrownBy(() -> new JwtUtil(LLAVE, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("expiracion-minutos");
    }

    @Test
    void generarToken_usaLaExpiracionConfigurada() {
        JwtUtil jwtUtil = new JwtUtil(LLAVE, 5);

        Claims claims = Jwts.parser()
                .setSigningKey(LLAVE.getBytes(StandardCharsets.UTF_8))
                .parseClaimsJws(jwtUtil.generarToken("admin"))
                .getBody();

        long duracionMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        // issuedAt se guarda en segundos, por eso se tolera 1 segundo de diferencia
        assertThat(duracionMs).isBetween(5 * 60 * 1000L - 1000, 5 * 60 * 1000L + 1000);
    }

    @Test
    void obtenerUsuario_tokenFirmadoConLaLlaveViejaDelCodigo_esRechazado() {
        // Token que cualquiera podía fabricar con la llave publicada en el repositorio
        String tokenFalsificado = Jwts.builder()
                .setSubject("admin")
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(SignatureAlgorithm.HS256, "andina2019secret")
                .compact();
        JwtUtil jwtUtil = new JwtUtil(LLAVE, 30);

        assertThatThrownBy(() -> jwtUtil.obtenerUsuario(tokenFalsificado))
                .isInstanceOf(SignatureException.class);
    }

    @Test
    void obtenerUsuario_tokenFirmadoConOtraLlave_esRechazado() {
        String token = new JwtUtil("otra-llave-distinta-de-al-menos-32-bytes!!", 30).generarToken("admin");
        JwtUtil jwtUtil = new JwtUtil(LLAVE, 30);

        assertThatThrownBy(() -> jwtUtil.obtenerUsuario(token))
                .isInstanceOf(SignatureException.class);
    }

    @Test
    void obtenerUsuario_tokenExpirado_esRechazado() {
        String tokenExpirado = Jwts.builder()
                .setSubject("admin")
                .setExpiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(SignatureAlgorithm.HS256, LLAVE.getBytes(StandardCharsets.UTF_8))
                .compact();
        JwtUtil jwtUtil = new JwtUtil(LLAVE, 30);

        assertThatThrownBy(() -> jwtUtil.obtenerUsuario(tokenExpirado))
                .isInstanceOf(ExpiredJwtException.class);
    }
}

package br.org.irede.taskmanagerapi.security;

import org.springframework.stereotype.Service;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    
    private static final String EMISSOR = "taskmanager-api";

    private final Algorithm algoritmo;
    private final long expiracaoMinutos;

    public JwtService(@Value("${api.jwt.segredo}") String segredo,
            @Value("${api.jwt.expiracao-minutos}") long expiracaoMinutos) {
        this.algoritmo = Algorithm.HMAC256(segredo);
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public String gerarToken(UserDetails usuario) {
        Instant agora = Instant.now();
        return JWT.create()
                .withIssuer(EMISSOR)                          // iss: quem emitiu
                .withSubject(usuario.getUsername())           // sub: o e-mail
                .withIssuedAt(agora)                          // iat
                .withExpiresAt(agora.plus(expiracaoMinutos, ChronoUnit.MINUTES)) // exp
                .sign(algoritmo);                             // assinatura HS256
    }

    public String validarEObterEmail(String token) {
        return JWT.require(algoritmo)
                .withIssuer(EMISSOR)
                .build()
                .verify(token)        // lança JWTVerificationException se for inválido/expirado
                .getSubject();
    }
    
}

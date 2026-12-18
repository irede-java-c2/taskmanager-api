package br.org.irede.taskmanagerapi.controller;

import br.org.irede.taskmanagerapi.dto.LoginRequestDTO;
import br.org.irede.taskmanagerapi.dto.TokenResponseDTO;
import br.org.irede.taskmanagerapi.exception.ErroResponse;
import br.org.irede.taskmanagerapi.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Autenticação", description = "Login e emissão do token JWT")
@SecurityRequirements //rota publica: sem cadeado no Swagger
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Faz login e devolve um token JWT",
            description = "Envie e-mail e senha. Use o token recebido no botão Authorize "
                    + "para chamar as rotas protegidas. O token vale por 120 minutos.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login realizado, token gerado"),
        @ApiResponse(responseCode = "400", description = "E-mail ou senha em branco, ou e-mail em formato inválido",
                content = @Content(schema = @Schema(implementation = ErroResponse.class))),
        @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PostMapping("/login")
    public TokenResponseDTO login(@Valid @RequestBody LoginRequestDTO dados) {
        //encontrar o usuario
        Authentication autenticacao = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dados.email(), dados.senha()));
        //gerar a identificacao(token)
        String token = jwtService.gerarToken((UserDetails) autenticacao.getPrincipal());
        return new TokenResponseDTO(token);
    }
}
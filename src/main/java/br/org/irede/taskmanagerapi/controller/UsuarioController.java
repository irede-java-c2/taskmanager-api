package br.org.irede.taskmanagerapi.controller;

import br.org.irede.taskmanagerapi.dto.UsuarioRequestDTO;
import br.org.irede.taskmanagerapi.dto.UsuarioResponseDTO;
import br.org.irede.taskmanagerapi.exception.ErroResponse;
import br.org.irede.taskmanagerapi.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Usuários", description = "Cadastro e consulta de usuários")
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Lista todos os usuários")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de usuários"),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content)
    })
    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Busca um usuário pelo id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(
            @Parameter(description = "Id do usuário", example = "1") @PathVariable Long id
    ) {
        return usuarioService.buscarPorId(id);
    }

    @Operation(summary = "Cadastra um usuário",
            description = "Rota pública. A senha é gravada com BCrypt. Depois do cadastro, faça login em /api/auth/login.")
    @SecurityRequirements //rota publica: sem cadeado no Swagger
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuário criado",
                content = @Content(schema = @Schema(implementation = UsuarioResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = ErroResponse.class))),
        @ApiResponse(responseCode = "409", description = "E-mail já cadastrado",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dados) {
        UsuarioResponseDTO usuarioCriado = usuarioService.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCriado);
    }

    @Operation(summary = "Atualiza nome, e-mail e senha de um usuário",
            description = "A nova senha também é gravada com BCrypt.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuário atualizado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = ErroResponse.class))),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                content = @Content(schema = @Schema(implementation = ErroResponse.class))),
        @ApiResponse(responseCode = "409", description = "E-mail já cadastrado para outro usuário",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(
            @Parameter(description = "Id do usuário", example = "1") @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestDTO dados
    ) {
        return usuarioService.atualizar(id, dados);
    }

    @Operation(summary = "Exclui um usuário e todas as tarefas dele")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuário excluído"),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Id do usuário", example = "1") @PathVariable Long id
    ) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
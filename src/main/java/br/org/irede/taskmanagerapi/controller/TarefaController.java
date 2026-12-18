package br.org.irede.taskmanagerapi.controller;

import br.org.irede.taskmanagerapi.dto.TarefaConclusaoDTO;
import br.org.irede.taskmanagerapi.dto.TarefaRequestDTO;
import br.org.irede.taskmanagerapi.dto.TarefaResponseDTO;
import br.org.irede.taskmanagerapi.exception.ErroResponse;
import br.org.irede.taskmanagerapi.filtro.TarefaFiltro;
import br.org.irede.taskmanagerapi.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tarefas", description = "Tarefas do usuário logado: cada um só vê e altera as suas")
@RestController
@RequestMapping("/api/v1/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @Operation(summary = "Lista as tarefas do usuário",
            description = "Aceita filtros e paginação. Tarefas de outros usuários nunca aparecem")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página com as tarefas do usuário logado"),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content)
    })
    @GetMapping
    public Page<TarefaResponseDTO> listar(
            @ParameterObject TarefaFiltro filtro,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable,
            //objeto que possui o usuario autenticado
            Authentication authentication
    ) {
        return tarefaService.listar(authentication.getName(), filtro, pageable);
    }

    @Operation(summary = "Busca uma tarefa do usuário pelo id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tarefa encontrada"),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Tarefa não existe ou pertence a outro usuário",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @GetMapping("/{id}")
    public TarefaResponseDTO buscarPorId(
            @Parameter(description = "Id da tarefa", example = "1") @PathVariable Long id,
            Authentication authentication
    ) {
        return tarefaService.buscarPorId(id, authentication.getName());
    }

    @Operation(summary = "Cria uma tarefa para o usuário logado",
            description = "O dono da tarefa é sempre o usuário do token")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Tarefa criada",
                content = @Content(schema = @Schema(implementation = TarefaResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = ErroResponse.class))),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "422", description = "Prazo no passado",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PostMapping
    public ResponseEntity<TarefaResponseDTO> criar(
            @Valid @RequestBody TarefaRequestDTO dados,
            Authentication authentication
    ) {
        TarefaResponseDTO tarefaCriada = tarefaService.criar(authentication.getName(), dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaCriada);
    }

    @Operation(summary = "Atualiza todos os dados de uma tarefa do usuário")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Tarefa atualizada"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = ErroResponse.class))),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Tarefa não existe ou pertence a outro usuário",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PutMapping("/{id}")
    public TarefaResponseDTO atualizar(
            @Parameter(description = "Id da tarefa", example = "1") @PathVariable Long id,
            @Valid @RequestBody TarefaRequestDTO dados,
            Authentication authentication
    ) {
        return tarefaService.atualizar(id, authentication.getName(), dados);
    }

    @Operation(summary = "Marca ou desmarca uma tarefa do usuário como concluída")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conclusão alterada"),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Tarefa não existe ou pertence a outro usuário",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PatchMapping("/{id}")
    public TarefaResponseDTO alterarConclusao(
            @Parameter(description = "Id da tarefa", example = "1") @PathVariable Long id,
            @RequestBody TarefaConclusaoDTO dados,
            Authentication authentication
    ) {
        return tarefaService.alterarConclusao(id, authentication.getName(), dados.concluida());
    }

    @Operation(summary = "Exclui uma tarefa do usuário")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Tarefa excluída"),
        @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Tarefa não existe ou pertence a outro usuário",
                content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Id da tarefa", example = "1") @PathVariable Long id,
            Authentication authentication
    ) {
        tarefaService.excluir(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
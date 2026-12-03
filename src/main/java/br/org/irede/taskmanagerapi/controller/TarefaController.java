package br.org.irede.taskmanagerapi.controller;

import br.org.irede.taskmanagerapi.dto.TarefaResponseDTO;
import br.org.irede.taskmanagerapi.dto.TarefaRequestDTO;
import br.org.irede.taskmanagerapi.dto.TarefaConclusaoDTO;
import br.org.irede.taskmanagerapi.filtro.TarefaFiltro;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import br.org.irede.taskmanagerapi.service.TarefaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/tarefas")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    public Page<TarefaResponseDTO> listar(TarefaFiltro filtro,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return tarefaService.listar(filtro, pageable);
    }

    @GetMapping("/{id}")
    public TarefaResponseDTO buscarPorId(@PathVariable Long id) {
        return tarefaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<TarefaResponseDTO> criar(
            @Valid @RequestBody TarefaRequestDTO dados,
            @RequestParam Long usuarioId
    ) {
        TarefaResponseDTO tarefaCriada = tarefaService.criar(usuarioId, dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaCriada);
    }

    @PutMapping("/{id}")
    public TarefaResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody TarefaRequestDTO dados) {
        return tarefaService.atualizar(id, dados);
    }

    @PatchMapping("/{id}")
    public TarefaResponseDTO alterarConclusao(@PathVariable Long id, @RequestBody TarefaConclusaoDTO dados) {
        return tarefaService.alterarConclusao(id, dados.concluida());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        tarefaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

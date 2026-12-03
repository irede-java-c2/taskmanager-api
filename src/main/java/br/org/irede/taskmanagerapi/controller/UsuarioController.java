package br.org.irede.taskmanagerapi.controller;

import br.org.irede.taskmanagerapi.dto.TarefaRequestDTO;
import br.org.irede.taskmanagerapi.dto.TarefaResponseDTO;
import br.org.irede.taskmanagerapi.dto.UsuarioRequestDTO;
import br.org.irede.taskmanagerapi.dto.UsuarioResponseDTO;
import br.org.irede.taskmanagerapi.service.TarefaService;
import br.org.irede.taskmanagerapi.service.UsuarioService;
import jakarta.validation.Valid;
import java.net.URI;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final TarefaService tarefaService;

    public UsuarioController(UsuarioService usuarioService, TarefaService tarefaService) {
        this.usuarioService = usuarioService;
        this.tarefaService = tarefaService;
    }

    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @GetMapping("/{usuarioId}/tarefas")
    public List<TarefaResponseDTO> listarTarefas(@PathVariable Long usuarioId) {
        return tarefaService.listarPorUsuario(usuarioId);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dados) {
        UsuarioResponseDTO usuarioCriado = usuarioService.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCriado);
    }

    @PostMapping("/{usuarioId}/tarefas")
    public ResponseEntity<TarefaResponseDTO> criarTarefa(
            @PathVariable Long usuarioId,
            @Valid @RequestBody TarefaRequestDTO dados
    ) {
        TarefaResponseDTO criada = tarefaService.criar(usuarioId, dados);
        URI local = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/tarefas/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(local).body(criada);
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequestDTO dados) {
        return usuarioService.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}

package br.org.irede.taskmanagerapi.dto;

import br.org.irede.taskmanagerapi.model.Usuario;
import br.org.irede.taskmanagerapi.model.Tarefa;
import java.util.List;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        List<String> tarefas
        ) {

    public static UsuarioResponseDTO de(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTarefas().stream().map(Tarefa::getTitulo).toList()
        );
    }
}

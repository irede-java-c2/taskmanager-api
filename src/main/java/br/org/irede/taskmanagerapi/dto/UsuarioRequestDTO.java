package br.org.irede.taskmanagerapi.dto;

import br.org.irede.taskmanagerapi.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
        @NotBlank
        String nome,
        @NotBlank
        @Email
        String email,
        @NotBlank
        @Size(min = 6, message = "A senha deve ter ao menos 6 caracteres")
        String senha
        ) {

    public void copiarPara(Usuario usuario) {
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(senha);
    }
}

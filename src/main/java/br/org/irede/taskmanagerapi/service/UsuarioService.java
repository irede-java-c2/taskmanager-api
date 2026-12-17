package br.org.irede.taskmanagerapi.service;

import br.org.irede.taskmanagerapi.dto.UsuarioRequestDTO;
import br.org.irede.taskmanagerapi.dto.UsuarioResponseDTO;
import br.org.irede.taskmanagerapi.exception.UsuarioNaoEncontradoException;
import br.org.irede.taskmanagerapi.model.Usuario;
import br.org.irede.taskmanagerapi.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;//auxilia na criptografia

    public UsuarioService(UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioResponseDTO::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        return UsuarioResponseDTO.de(buscarUsuario(id));
    }

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dados) {
        Usuario usuario = new Usuario();
        dados.copiarPara(usuario);
        usuario.setSenha(passwordEncoder.encode(dados.senha()));
        Usuario salva = usuarioRepository.save(usuario);

        return UsuarioResponseDTO.de(salva);
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioRequestDTO dados) {
        Usuario usuario = buscarUsuario(id);
        dados.copiarPara(usuario);
        usuario.setSenha(passwordEncoder.encode(dados.senha()));
        return UsuarioResponseDTO.de(usuario);
    }

    @Transactional
    public void excluir(Long id) {
        usuarioRepository.delete(buscarUsuario(id));
    }

    private Usuario buscarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(
                () -> new UsuarioNaoEncontradoException(id)
        );

        return usuario;
    }
}

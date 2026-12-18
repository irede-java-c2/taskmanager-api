package br.org.irede.taskmanagerapi.service;

import br.org.irede.taskmanagerapi.dto.TarefaRequestDTO;
import br.org.irede.taskmanagerapi.dto.TarefaResponseDTO;
import br.org.irede.taskmanagerapi.exception.RegraNegocioException;
import br.org.irede.taskmanagerapi.exception.TarefaNaoEncontradaException;
import br.org.irede.taskmanagerapi.filtro.TarefaFiltro;
import br.org.irede.taskmanagerapi.model.Tarefa;
import br.org.irede.taskmanagerapi.model.Usuario;
import br.org.irede.taskmanagerapi.repository.TarefaRepository;
import br.org.irede.taskmanagerapi.repository.UsuarioRepository;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TarefaService {

    private final UsuarioRepository usuarioRepository;
    private final TarefaRepository tarefaRepository;

    public TarefaService(UsuarioRepository usuarioRepository, TarefaRepository tarefaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional(readOnly = true)
    public Page<TarefaResponseDTO> listar(String email, TarefaFiltro filtro, Pageable pageable) {
        //buscando o usuario da base
        Usuario logado = buscarUsuarioLogado(email);
        //adicionando como filtro (ignora qualquer usuarioId vindo da URL)
        filtro.setUsuarioId(logado.getId());
        return tarefaRepository.buscarComFiltros(filtro, pageable).map(TarefaResponseDTO::de);
    }

    @Transactional(readOnly = true)
    public TarefaResponseDTO buscarPorId(Long id, String email) {
        return TarefaResponseDTO.de(buscarTarefaDoUsuario(id, email));
    }

    @Transactional
    public TarefaResponseDTO criar(String email, TarefaRequestDTO dados) {
        if (dados.prazo() != null && dados.prazo().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("O prazo não pode estar no passado");
        }

        //o dono da tarefa é sempre o usuario da sessao
        Usuario dono = buscarUsuarioLogado(email);

        Tarefa tarefa = new Tarefa();
        dados.copiarPara(tarefa);
        tarefa.setUsuario(dono);
        Tarefa salva = tarefaRepository.save(tarefa);

        return TarefaResponseDTO.de(salva);
    }

    @Transactional
    public TarefaResponseDTO atualizar(Long id, String email, TarefaRequestDTO dados) {
        Tarefa tarefa = buscarTarefaDoUsuario(id, email);
        dados.copiarPara(tarefa);
        return TarefaResponseDTO.de(tarefa);
    }

    @Transactional
    public TarefaResponseDTO alterarConclusao(Long id, String email, boolean concluida) {
        Tarefa tarefa = buscarTarefaDoUsuario(id, email);
        tarefa.setConcluida(concluida);
        return TarefaResponseDTO.de(tarefa);
    }

    @Transactional
    public void excluir(Long id, String email) {
        tarefaRepository.delete(buscarTarefaDoUsuario(id, email));
    }

    //o JwtAuthFilter ja confirmou que este e-mail existe
    private Usuario buscarUsuarioLogado(String email) {
        return usuarioRepository.findByEmail(email).orElseThrow();
    }

    //tarefa inexistente OU de outro usuario: as duas respondem 404
    private Tarefa buscarTarefaDoUsuario(Long id, String email) {
        return tarefaRepository.findByIdAndUsuarioEmail(id, email)
                .orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }
}
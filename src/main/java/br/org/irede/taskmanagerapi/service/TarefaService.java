package br.org.irede.taskmanagerapi.service;

import br.org.irede.taskmanagerapi.dto.TarefaRequestDTO;
import br.org.irede.taskmanagerapi.dto.TarefaResponseDTO;
import br.org.irede.taskmanagerapi.exception.RegraNegocioException;
import br.org.irede.taskmanagerapi.exception.TarefaNaoEncontradaException;
import br.org.irede.taskmanagerapi.exception.UsuarioNaoEncontradoException;
import br.org.irede.taskmanagerapi.filtro.TarefaFiltro;
import br.org.irede.taskmanagerapi.model.Tarefa;
import br.org.irede.taskmanagerapi.model.Usuario;
import br.org.irede.taskmanagerapi.repository.TarefaRepository;
import br.org.irede.taskmanagerapi.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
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
    public Page<TarefaResponseDTO> listar(TarefaFiltro filtro, Pageable pageable) {
        return tarefaRepository.buscarComFiltros(filtro, pageable).map(TarefaResponseDTO::de);
    }

    @Transactional(readOnly = true)
    public List<TarefaResponseDTO> listarPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new UsuarioNaoEncontradoException(usuarioId);
        }

        return tarefaRepository.findByUsuarioId(usuarioId).stream()
                .map(TarefaResponseDTO::de).toList();
    }

    @Transactional(readOnly = true)
    public TarefaResponseDTO buscarPorId(Long id) {
        return TarefaResponseDTO.de(buscarTarefa(id));
    }

    @Transactional
    public TarefaResponseDTO criar(Long usuarioId, TarefaRequestDTO dados) {
        if (dados.prazo() != null && dados.prazo().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("O prazo não pode estar no passado");
        }

        Usuario dono = usuarioRepository.findById(usuarioId).orElseThrow(
                () -> new UsuarioNaoEncontradoException(usuarioId)
        );

        Tarefa tarefa = new Tarefa();
        dados.copiarPara(tarefa);
        tarefa.setUsuario(dono);
        Tarefa salva = tarefaRepository.save(tarefa);

        return TarefaResponseDTO.de(salva);
    }

    @Transactional
    public TarefaResponseDTO atualizar(Long id, TarefaRequestDTO dados) {
        Tarefa tarefa = buscarTarefa(id);
        dados.copiarPara(tarefa);
        return TarefaResponseDTO.de(tarefa);
    }

    @Transactional
    public TarefaResponseDTO alterarConclusao(Long id, boolean concluida) {
        Tarefa tarefa = buscarTarefa(id);
        tarefa.setConcluida(concluida);
        return TarefaResponseDTO.de(tarefa);
    }

    @Transactional
    public void excluir(Long id) {
        tarefaRepository.delete(buscarTarefa(id));
    }

    private Tarefa buscarTarefa(Long id) {
        Tarefa tarefa = tarefaRepository.findById(id).orElseThrow(
                () -> new TarefaNaoEncontradaException(id)
        );

        return tarefa;
    }
}

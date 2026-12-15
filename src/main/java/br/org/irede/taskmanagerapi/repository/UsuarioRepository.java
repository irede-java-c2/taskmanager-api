package br.org.irede.taskmanagerapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.org.irede.taskmanagerapi.model.Usuario;
import java.util.Optional;
        
public interface UsuarioRepository extends JpaRepository<Usuario, Long>{
    
    Optional<Usuario> findByEmail(String email);
    
}

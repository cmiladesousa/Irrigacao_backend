package com.exemplo.irrigacao_backend.repository;

import com.exemplo.irrigacao_backend.model.Usuario;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface UsuarioRepository extends JpaRepository<Usuario,Long> {
 Optional<Usuario> findByEmail(String email);
 boolean existsByEmail(String email);
}

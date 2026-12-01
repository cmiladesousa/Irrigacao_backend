package com.exemplo.irrigacao_backend.repository;

import com.exemplo.irrigacao_backend.model.Planta;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface PlantaRepository extends JpaRepository<Planta,Long> {
 List<Planta> findByUsuario_IdAndAtivaTrueOrderByIdAsc(Long usuarioId);
 Optional<Planta> findByIdAndUsuario_IdAndAtivaTrue(Long id,Long usuarioId);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Planta p where p.id = :id and p.usuario.id = :usuarioId and p.ativa = true")
 Optional<Planta> bloquear(@Param("id") Long id,@Param("usuarioId") Long usuarioId);
 @Query("select p.id, p.usuario.id from Planta p where p.ativa = true and p.automatico = true")
 List<Object[]> candidatasAutomaticas();
 Optional<Planta> findByDispositivo_IdentificadorAndAtivaTrue(String identificador);
}

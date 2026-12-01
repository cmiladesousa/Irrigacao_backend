package com.exemplo.irrigacao_backend.repository;

import com.exemplo.irrigacao_backend.model.DispositivoIoT;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface DispositivoIoTRepository extends JpaRepository<DispositivoIoT,Long> {
 Optional<DispositivoIoT> findByIdentificador(String identificador);
 boolean existsByIdentificadorAndUsuario_Id(String identificador,Long usuarioId);
 boolean existsByIdentificador(String identificador);
 List<DispositivoIoT> findByUsuario_IdOrderByIdAsc(Long usuarioId);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select d from DispositivoIoT d where d.identificador = :identificador")
 Optional<DispositivoIoT> bloquear(@Param("identificador") String identificador);
}

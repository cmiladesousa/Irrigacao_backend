package com.exemplo.irrigacao_backend.repository;

import com.exemplo.irrigacao_backend.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AlertaRepository extends JpaRepository<Alerta,Long>{
 Optional<Alerta> findFirstByPlantaIdAndTipoOrderByDataHoraDesc(Long id,String tipo);
 List<Alerta> findTop100ByUsuarioIdOrderByDataHoraDesc(Long uid);
 Optional<Alerta> findByIdAndUsuarioId(Long id,Long uid);
}

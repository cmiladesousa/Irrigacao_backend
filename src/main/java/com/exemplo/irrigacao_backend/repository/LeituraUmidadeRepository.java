package com.exemplo.irrigacao_backend.repository;

import com.exemplo.irrigacao_backend.model.LeituraUmidade;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.Instant;
public interface LeituraUmidadeRepository extends JpaRepository<LeituraUmidade,Long> {
 Optional<LeituraUmidade> findFirstByDispositivoIdOrderByDataHoraDesc(String dispositivoId);
 List<LeituraUmidade> findTop100ByDispositivoIdOrderByDataHoraDesc(String dispositivoId);
 Optional<LeituraUmidade> findFirstByPlantaIdOrderByDataHoraDesc(Long plantaId);
 Optional<LeituraUmidade> findFirstByPlantaIdAndDispositivoIdAndDataHoraGreaterThanEqualOrderByDataHoraDesc(Long plantaId,String dispositivoId,Instant associadoEm);
 List<LeituraUmidade> findTop100ByPlantaIdOrderByDataHoraDesc(Long plantaId);
}

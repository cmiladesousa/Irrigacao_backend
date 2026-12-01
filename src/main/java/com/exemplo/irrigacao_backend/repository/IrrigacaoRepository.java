package com.exemplo.irrigacao_backend.repository;

import com.exemplo.irrigacao_backend.model.Irrigacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface IrrigacaoRepository extends JpaRepository<Irrigacao,Long>{
 Optional<Irrigacao> findFirstByDispositivoIdAndSessaoOrderBySeqDesc(String d,String s);
 Optional<Irrigacao> findFirstByDispositivoIdOrderByIdDesc(String d);
 Optional<Irrigacao> findByDispositivoIdAndSessaoAndSeq(String d,String s,long q);
 List<Irrigacao> findByDispositivoIdAndSessaoNotAndStatusIn(String d,String s,List<String> status);
 List<Irrigacao> findTop100ByPlantaIdAndUsuarioIdAndAcaoOrderByIdDesc(Long p,Long u,String acao);
 Optional<Irrigacao> findFirstByPlantaIdAndAcaoOrderByIdDesc(Long p,String a);
}

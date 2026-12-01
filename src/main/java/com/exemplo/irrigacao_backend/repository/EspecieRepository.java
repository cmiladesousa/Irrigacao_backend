package com.exemplo.irrigacao_backend.repository;

import com.exemplo.irrigacao_backend.model.Especie;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface EspecieRepository extends JpaRepository<Especie,Long> {
 
}

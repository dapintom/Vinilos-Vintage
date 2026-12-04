package com.vinilosvintage.repository;

import com.vinilosvintage.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    Optional<Resena> findByCodigoDemo(String codigoDemo);
    boolean existsByCodigoDemo(String codigoDemo);
    List<Resena> findByProductoId(Long id);
}

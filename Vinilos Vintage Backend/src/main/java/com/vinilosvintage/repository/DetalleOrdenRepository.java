package com.vinilosvintage.repository;

import com.vinilosvintage.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface DetalleOrdenRepository extends JpaRepository<DetalleOrden, Long> {
    @Query("select d.producto.id from DetalleOrden d where d.producto is not null group by d.producto.id order by sum(d.cantidad) desc, d.producto.id asc")
    List<Long> populares(org.springframework.data.domain.Pageable pageable);
    List<DetalleOrden> findByOrdenId(Long id);
}

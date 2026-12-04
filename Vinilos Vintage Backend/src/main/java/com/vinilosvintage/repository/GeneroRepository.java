package com.vinilosvintage.repository;

import com.vinilosvintage.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface GeneroRepository extends JpaRepository<Genero, Long> {
}

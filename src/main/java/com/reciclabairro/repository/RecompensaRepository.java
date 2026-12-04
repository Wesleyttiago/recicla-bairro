package com.reciclabairro.repository;

import com.reciclabairro.model.bonificacao.Recompensa;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RecompensaRepository extends JpaRepository<Recompensa, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Recompensa e where e.id=:id") Optional<Recompensa> bloquear(@Param("id") Long id);
}

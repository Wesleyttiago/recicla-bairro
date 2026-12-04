package com.reciclabairro.repository;

import com.reciclabairro.model.bonificacao.Parceiro;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ParceiroRepository extends JpaRepository<Parceiro, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Parceiro e where e.id=:id") Optional<Parceiro> bloquear(@Param("id") Long id);
}

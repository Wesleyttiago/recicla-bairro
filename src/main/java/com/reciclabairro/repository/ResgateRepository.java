package com.reciclabairro.repository;

import com.reciclabairro.model.bonificacao.Resgate;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ResgateRepository extends JpaRepository<Resgate, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Resgate e where e.id=:id") Optional<Resgate> bloquear(@Param("id") Long id);
    Optional<Resgate> findByChave(String chave);
    @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<Resgate> findByCodigoVoucher(String codigoVoucher);
}

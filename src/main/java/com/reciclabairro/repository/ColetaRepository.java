package com.reciclabairro.repository;

import com.reciclabairro.model.coleta.Coleta;
import com.reciclabairro.model.enums.StatusColeta;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ColetaRepository extends JpaRepository<Coleta, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Coleta e where e.id=:id") Optional<Coleta> bloquear(@Param("id") Long id);
    long countBySolicitanteIdAndStatusIn(Long id, Collection<StatusColeta> status);
}

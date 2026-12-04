package com.reciclabairro.repository;

import com.reciclabairro.model.coleta.HistoricoPesagem;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface HistoricoPesagemRepository extends JpaRepository<HistoricoPesagem, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from HistoricoPesagem e where e.id=:id") Optional<HistoricoPesagem> bloquear(@Param("id") Long id);
    Optional<HistoricoPesagem> findByColetaId(Long id);
    @Query("select h.coleta.id from HistoricoPesagem h where h.confirmado=false and h.contestado=false and h.dataConclusao<=:limite") List<Long> pendentes(@Param("limite") java.time.LocalDateTime limite);
}

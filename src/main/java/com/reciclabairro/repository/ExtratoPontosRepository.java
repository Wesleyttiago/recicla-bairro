package com.reciclabairro.repository;

import com.reciclabairro.model.bonificacao.ExtratoPontos;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ExtratoPontosRepository extends JpaRepository<ExtratoPontos, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from ExtratoPontos e where e.id=:id") Optional<ExtratoPontos> bloquear(@Param("id") Long id);
    List<ExtratoPontos> findByUsuarioIdOrderByIdAsc(Long id);
    @Query("select coalesce(sum(e.pontos),0) from ExtratoPontos e where e.usuario.id=:id") long saldo(@Param("id") Long id);
}

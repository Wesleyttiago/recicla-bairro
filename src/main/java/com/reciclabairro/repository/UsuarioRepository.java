package com.reciclabairro.repository;

import com.reciclabairro.model.usuario.Usuario;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Usuario e where e.id=:id") Optional<Usuario> bloquear(@Param("id") Long id);
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
}

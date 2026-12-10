package com.mecreis.repository;
import com.mecreis.model.*;
import com.mecreis.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
public interface PecaRepository extends JpaRepository<Peca,Long> { boolean existsByCodigo(String codigo);
Page<Peca> findByDescricaoContainingIgnoreCase(String descricao, Pageable pageable);
@Query("select count(p) from Peca p where p.quantidade <= p.estoqueMinimo") long contarEstoqueBaixo();
@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Peca p where p.id = :id") Optional<Peca> bloquear(@Param("id") Long id); }

package com.mecreis.repository;
import com.mecreis.model.*;
import com.mecreis.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
public interface ServicoRepository extends JpaRepository<Servico,Long> { Page<Servico> findByStatus(StatusServico status, Pageable pageable);
Page<Servico> findByVeiculoClienteId(Long clienteId, Pageable pageable);
Page<Servico> findByVeiculoClienteIdAndStatus(Long clienteId, StatusServico status, Pageable pageable);
long countByStatus(StatusServico status);
long countByStatusAndConcluidoEmBetween(StatusServico status, LocalDateTime inicio, LocalDateTime fim);
@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from Servico s where s.id = :id") Optional<Servico> bloquear(@Param("id") Long id); }

package com.mecreis.repository;
import com.mecreis.model.*;
import com.mecreis.model.enums.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.LocalDateTime;
public interface AgendamentoRepository extends JpaRepository<Agendamento,Long> { Page<Agendamento> findByVeiculoClienteId(Long clienteId, Pageable pageable);
long countByDataHoraBetweenAndStatusIn(LocalDateTime inicio, LocalDateTime fim, Collection<StatusAgendamento> status);
List<Agendamento> findTop10ByDataHoraGreaterThanEqualAndStatusInOrderByDataHoraAsc(LocalDateTime data, Collection<StatusAgendamento> status);
@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from Agendamento a where a.id = :id") Optional<Agendamento> bloquear(@Param("id") Long id); }

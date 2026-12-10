package com.mecreis.service;
import com.mecreis.model.*;
import com.mecreis.model.enums.*;
import com.mecreis.repository.*;
import com.mecreis.dto.Requests.*;
import com.mecreis.dto.Responses.*;
import com.mecreis.mapper.ModelMapper;
import com.mecreis.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;

@Service @Transactional(readOnly=true)
public class DashboardService {
 private final AgendamentoRepository agendamentos;
 private final ServicoRepository servicos;
 private final PecaRepository pecas; public DashboardService(AgendamentoRepository agendamentos,ServicoRepository servicos,PecaRepository pecas){this.agendamentos=agendamentos;this.servicos=servicos;this.pecas=pecas;}

 public DashboardView resumo(){
  var hoje=LocalDate.now();var inicio=hoje.withDayOfMonth(1).atStartOfDay();var fim=inicio.plusMonths(1).minusNanos(1000);
  var ativos=List.of(StatusAgendamento.SOLICITADO,StatusAgendamento.CONFIRMADO);
  return new DashboardView(agendamentos.countByDataHoraBetweenAndStatusIn(hoje.atStartOfDay(),hoje.plusDays(1).atStartOfDay().minusNanos(1000),ativos),
   servicos.countByStatus(StatusServico.EM_ANDAMENTO),servicos.countByStatusAndConcluidoEmBetween(StatusServico.CONCLUIDO,inicio,fim),pecas.contarEstoqueBaixo(),
   agendamentos.findTop10ByDataHoraGreaterThanEqualAndStatusInOrderByDataHoraAsc(LocalDateTime.now(),ativos).stream().map(ModelMapper::agendamento).toList());
 }

}

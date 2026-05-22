package com.estetica.repository;

import com.estetica.model.Agendamento;
import com.estetica.model.Agendamento.StatusAgendamento;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AgendamentoRepository extends MongoRepository<Agendamento, String> {

    List<Agendamento> findByClienteId(String clienteId);

    // Busca por data exata — usado para verificar slots ocupados
    List<Agendamento> findByDataServico(LocalDate data);

    // Busca por data exata com ordenação — usado na agenda diária do admin
    List<Agendamento> findByDataServicoOrderByHoraServicoAsc(LocalDate data);

    // Busca por intervalo de datas com ordenação — usado na agenda semanal
    List<Agendamento> findByDataServicoBetweenOrderByDataServicoAscHoraServicoAsc(
            LocalDate inicio, LocalDate fim);

    List<Agendamento> findByStatus(StatusAgendamento status);
    List<Agendamento> findByClienteIdAndStatus(String clienteId, StatusAgendamento status);

    // Verifica conflito de horário
    List<Agendamento> findByDataServicoAndHoraServicoAndStatusNot(
            LocalDate data, LocalTime hora, StatusAgendamento status);

    // Todos os agendamentos ordenados por data e hora (para listagens gerais)
    List<Agendamento> findAllByOrderByDataServicoAscHoraServicoAsc();

    long countByStatus(StatusAgendamento status);
    long countByDataServico(LocalDate data);
}

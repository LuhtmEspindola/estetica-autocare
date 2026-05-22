package com.estetica.service;

import com.estetica.model.Agendamento;
import com.estetica.model.Agendamento.StatusAgendamento;
import com.estetica.model.Cliente;
import com.estetica.model.TipoServico;
import com.estetica.repository.AgendamentoRepository;
import com.estetica.repository.ClienteRepository;
import com.estetica.repository.TipoServicoRepository;
import com.estetica.repository.FuncionarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class AgendamentoService {

    // Horários disponíveis para agendamento (08h às 17h, de hora em hora)
    private static final List<LocalTime> HORARIOS_DISPONIVEIS = List.of(
            LocalTime.of(8, 0), LocalTime.of(9, 0), LocalTime.of(10, 0),
            LocalTime.of(11, 0), LocalTime.of(13, 0), LocalTime.of(14, 0),
            LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0)
    );

    @Autowired private AgendamentoRepository agendamentoRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private TipoServicoRepository tipoServicoRepository;
    @Autowired private FuncionarioRepository funcionarioRepository;

    // ── Leitura ───────────────────────────────────────────────────────────────

    public List<Agendamento> listarTodos() {
        return agendamentoRepository.findAllByOrderByDataServicoAscHoraServicoAsc();
    }

    public List<Agendamento> listarPorCliente(String clienteId) {
        return agendamentoRepository.findByClienteId(clienteId);
    }

    public List<Agendamento> listarPorData(LocalDate data) {
        return agendamentoRepository.findByDataServicoOrderByHoraServicoAsc(data);
    }

    public List<Agendamento> listarSemana(LocalDate inicio) {
        return agendamentoRepository
                .findByDataServicoBetweenOrderByDataServicoAscHoraServicoAsc(
                        inicio, inicio.plusDays(6));
    }

    public Optional<Agendamento> buscarPorId(String id) {
        return agendamentoRepository.findById(id);
    }

    public List<LocalTime> horariosDisponiveis(LocalDate data) {
        return HORARIOS_DISPONIVEIS.stream()
                .filter(h -> !horasOcupadas(data).contains(h))
                .toList();
    }

    /** Retorna TODOS os slots com flag ocupado/livre — usado na tela de seleção. */
    public List<com.estetica.model.HorarioSlot> horariosComStatus(LocalDate data) {
        List<LocalTime> ocupadas = horasOcupadas(data);
        return HORARIOS_DISPONIVEIS.stream()
                .map(h -> new com.estetica.model.HorarioSlot(h, ocupadas.contains(h)))
                .toList();
    }

    /** Igual a horariosComStatus mas ignora o próprio agendamento (reagendamento). */
    public List<com.estetica.model.HorarioSlot> horariosComStatusIgnorando(LocalDate data, String agendamentoId) {
        List<LocalTime> ocupadas = agendamentoRepository
                .findByDataServico(data)          // busca exata por data — corrige bug do Between
                .stream()
                .filter(a -> a.getStatus() != StatusAgendamento.CANCELADO)
                .filter(a -> !a.getId().equals(agendamentoId))
                .map(Agendamento::getHoraServico)
                .toList();
        return HORARIOS_DISPONIVEIS.stream()
                .map(h -> new com.estetica.model.HorarioSlot(h, ocupadas.contains(h)))
                .toList();
    }

    private List<LocalTime> horasOcupadas(LocalDate data) {
        return agendamentoRepository
                .findByDataServico(data)          // busca exata por data — corrige bug do Between
                .stream()
                .filter(a -> a.getStatus() != StatusAgendamento.CANCELADO)
                .map(Agendamento::getHoraServico)
                .toList();
    }

    // ── Criação ───────────────────────────────────────────────────────────────

    public Agendamento agendar(String clienteId, String tipoServicoId,
                               LocalDate data, LocalTime hora,
                               String placaVeiculo, String observacoes) {

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
        TipoServico servico = tipoServicoRepository.findById(tipoServicoId)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de serviço não encontrado."));

        if (data.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Não é possível agendar para uma data passada.");
        }
        if (data.equals(LocalDate.now()) && hora.isBefore(LocalTime.now())) {
            throw new IllegalArgumentException("Horário solicitado já passou.");
        }

        // Verificar conflito de horário
        List<Agendamento> conflitos = agendamentoRepository
                .findByDataServicoAndHoraServicoAndStatusNot(data, hora, StatusAgendamento.CANCELADO);
        if (!conflitos.isEmpty()) {
            throw new IllegalArgumentException(
                    "Horário " + hora + " no dia " + data + " já está ocupado. Escolha outro horário.");
        }

        Agendamento ag = new Agendamento();
        ag.setClienteId(clienteId);
        ag.setNomeCliente(cliente.getNome());
        ag.setEmailCliente(cliente.getEmail());
        ag.setTipoServicoId(tipoServicoId);
        ag.setNomeTipoServico(servico.getNome());
        ag.setValorServico(servico.getPreco());
        ag.setDataServico(data);
        ag.setHoraServico(hora);
        ag.setPlacaVeiculo(placaVeiculo != null ? placaVeiculo.toUpperCase().trim() : "");
        ag.setObservacoes(observacoes);

        return agendamentoRepository.save(ag);
    }

    // ── Edição ────────────────────────────────────────────────────────────────

    public Agendamento reagendar(String id, LocalDate novaData, LocalTime novaHora, String obs) {
        return reagendar(id, novaData, novaHora, null, obs);
    }

    public Agendamento reagendar(String id, LocalDate novaData, LocalTime novaHora,
                                 String novoTipoServicoId, String obs) {
        Agendamento ag = agendamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));

        if (!ag.podeEditar()) {
            throw new IllegalStateException("Este agendamento não pode ser editado no status atual: " + ag.getStatusLabel());
        }
        if (novaData.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Não é possível reagendar para uma data passada.");
        }

        // Verificar conflito, ignorando o próprio agendamento
        List<Agendamento> conflitos = agendamentoRepository
                .findByDataServicoAndHoraServicoAndStatusNot(novaData, novaHora, StatusAgendamento.CANCELADO)
                .stream()
                .filter(a -> !a.getId().equals(id))
                .toList();
        if (!conflitos.isEmpty()) {
            throw new IllegalArgumentException("Horário já ocupado. Escolha outro horário.");
        }

        ag.setDataServico(novaData);
        ag.setHoraServico(novaHora);
        if (obs != null && !obs.isBlank()) ag.setObservacoes(obs);

        // Atualizar tipo de serviço se informado
        if (novoTipoServicoId != null && !novoTipoServicoId.isBlank()) {
            tipoServicoRepository.findById(novoTipoServicoId).ifPresent(ts -> {
                ag.setTipoServicoId(ts.getId());
                ag.setNomeTipoServico(ts.getNome());
                ag.setValorServico(ts.getPreco());
            });
        }

        return agendamentoRepository.save(ag);
    }

    // ── Cancelamento ─────────────────────────────────────────────────────────

    public void cancelarPorCliente(String id, String clienteId, String motivo) {
        Agendamento ag = agendamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));
        if (!ag.getClienteId().equals(clienteId)) {
            throw new SecurityException("Acesso negado.");
        }
        ag.cancelar(motivo, "cliente");
        agendamentoRepository.save(ag);
    }

    public void cancelarPorGestor(String id, String motivo) {
        Agendamento ag = agendamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));
        ag.cancelar(motivo, "gestor");
        agendamentoRepository.save(ag);
    }

    public void confirmar(String id) {
        Agendamento ag = agendamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));
        ag.confirmar();
        agendamentoRepository.save(ag);
    }

    public void concluir(String id) {
        Agendamento ag = agendamentoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));
        ag.concluir();
        agendamentoRepository.save(ag);
    }

    // ── Funcionário ───────────────────────────────────────────────────────────

    public Agendamento atribuirFuncionario(String agendamentoId, String funcionarioId) {
        Agendamento ag = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));
        if (funcionarioId == null || funcionarioId.isBlank()) {
            ag.setFuncionarioId(null);
            ag.setNomeFuncionario(null);
        } else {
            funcionarioRepository.findById(funcionarioId).ifPresent(f -> {
                ag.setFuncionarioId(f.getId());
                ag.setNomeFuncionario(f.getNome() + " — " + f.getCargo());
            });
        }
        return agendamentoRepository.save(ag);
    }

    // ── Estatísticas para dashboard ───────────────────────────────────────────

    public long totalPendentes() {
        return agendamentoRepository.countByStatus(StatusAgendamento.PENDENTE);
    }

    public long totalHoje() {
        return agendamentoRepository.countByDataServico(LocalDate.now());
    }

    public long totalConcluidos() {
        return agendamentoRepository.countByStatus(StatusAgendamento.CONCLUIDO);
    }

    public long totalCancelados() {
        return agendamentoRepository.countByStatus(StatusAgendamento.CANCELADO);
    }
}

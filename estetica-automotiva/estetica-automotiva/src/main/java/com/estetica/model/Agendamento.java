package com.estetica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa um agendamento de serviço feito por um cliente.
 * Controla o ciclo de vida via StatusAgendamento.
 */
@Document(collection = "agendamentos")
public class Agendamento {

    /**
     * Estados possíveis de um agendamento.
     */
    public enum StatusAgendamento {
        PENDENTE,    // agendado, aguardando atendimento
        CONFIRMADO,  // gestor confirmou
        CONCLUIDO,   // serviço realizado
        CANCELADO    // cancelado pelo cliente ou gestor
    }

    @Id
    private String id;

    // ── Dados do cliente ──────────────────────────────────────────────────────
    private String clienteId;
    private String nomeCliente;      // desnormalizado para listagens
    private String emailCliente;     // desnormalizado
    private String placaVeiculo;

    // ── Dados do serviço ──────────────────────────────────────────────────────
    private String tipoServicoId;
    private String nomeTipoServico;  // desnormalizado
    private double valorServico;     // preço vigente no momento do agendamento

    // ── Agenda ────────────────────────────────────────────────────────────────
    private LocalDate dataServico;
    private LocalTime horaServico;
    private LocalDateTime dataAgendamento;
    private String observacoes;

    // ── Status ────────────────────────────────────────────────────────────────
    private StatusAgendamento status;
    private String motivoCancelamento;
    private LocalDateTime dataCancelamento;
    private String canceladoPor;     // "cliente" ou "gestor"

    // ── Funcionário responsável (visível apenas para o gestor) ────────────────
    private String funcionarioId;
    private String nomeFuncionario;

    public Agendamento() {
        this.status = StatusAgendamento.PENDENTE;
        this.dataAgendamento = LocalDateTime.now();
    }

    // ── Métodos de negócio ────────────────────────────────────────────────────

    public void confirmar() {
        if (status != StatusAgendamento.PENDENTE) {
            throw new IllegalStateException("Apenas agendamentos pendentes podem ser confirmados.");
        }
        this.status = StatusAgendamento.CONFIRMADO;
    }

    public void concluir() {
        if (status == StatusAgendamento.CANCELADO) {
            throw new IllegalStateException("Agendamento cancelado não pode ser concluído.");
        }
        this.status = StatusAgendamento.CONCLUIDO;
    }

    public void cancelar(String motivo, String canceladoPor) {
        if (status == StatusAgendamento.CONCLUIDO) {
            throw new IllegalStateException("Agendamento já concluído não pode ser cancelado.");
        }
        this.status = StatusAgendamento.CANCELADO;
        this.motivoCancelamento = motivo;
        this.canceladoPor = canceladoPor;
        this.dataCancelamento = LocalDateTime.now();
    }

    public boolean podeCancelar() {
        return status == StatusAgendamento.PENDENTE || status == StatusAgendamento.CONFIRMADO;
    }

    public boolean podeEditar() {
        return status == StatusAgendamento.PENDENTE;
    }

    // ── Helpers de exibição ───────────────────────────────────────────────────

    public String getStatusLabel() {
        return switch (status) {
            case PENDENTE   -> "Pendente";
            case CONFIRMADO -> "Confirmado";
            case CONCLUIDO  -> "Concluído";
            case CANCELADO  -> "Cancelado";
        };
    }

    public String getStatusBadge() {
        return switch (status) {
            case PENDENTE   -> "badge-amber";
            case CONFIRMADO -> "badge-blue";
            case CONCLUIDO  -> "badge-green";
            case CANCELADO  -> "badge-rose";
        };
    }

    public String getDataFormatada() {
        if (dataServico == null) return "";
        return dataServico.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getHoraFormatada() {
        if (horaServico == null) return "";
        return horaServico.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public String getValorFormatado() {
        return String.format("R$ %.2f", valorServico).replace(".", ",");
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getClienteId() { return clienteId; }
    public void setClienteId(String clienteId) { this.clienteId = clienteId; }

    public String getNomeCliente() { return nomeCliente; }
    public void setNomeCliente(String nomeCliente) { this.nomeCliente = nomeCliente; }

    public String getEmailCliente() { return emailCliente; }
    public void setEmailCliente(String emailCliente) { this.emailCliente = emailCliente; }

    public String getPlacaVeiculo() { return placaVeiculo; }
    public void setPlacaVeiculo(String placaVeiculo) { this.placaVeiculo = placaVeiculo; }

    public String getTipoServicoId() { return tipoServicoId; }
    public void setTipoServicoId(String tipoServicoId) { this.tipoServicoId = tipoServicoId; }

    public String getNomeTipoServico() { return nomeTipoServico; }
    public void setNomeTipoServico(String nomeTipoServico) { this.nomeTipoServico = nomeTipoServico; }

    public double getValorServico() { return valorServico; }
    public void setValorServico(double valorServico) { this.valorServico = valorServico; }

    public LocalDate getDataServico() { return dataServico; }
    public void setDataServico(LocalDate dataServico) { this.dataServico = dataServico; }

    public LocalTime getHoraServico() { return horaServico; }
    public void setHoraServico(LocalTime horaServico) { this.horaServico = horaServico; }

    public LocalDateTime getDataAgendamento() { return dataAgendamento; }
    public void setDataAgendamento(LocalDateTime dataAgendamento) { this.dataAgendamento = dataAgendamento; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public StatusAgendamento getStatus() { return status; }
    public void setStatus(StatusAgendamento status) { this.status = status; }

    public String getMotivoCancelamento() { return motivoCancelamento; }
    public void setMotivoCancelamento(String motivoCancelamento) { this.motivoCancelamento = motivoCancelamento; }

    public LocalDateTime getDataCancelamento() { return dataCancelamento; }
    public void setDataCancelamento(LocalDateTime dataCancelamento) { this.dataCancelamento = dataCancelamento; }

    public String getCanceladoPor() { return canceladoPor; }
    public void setCanceladoPor(String canceladoPor) { this.canceladoPor = canceladoPor; }

    public String getFuncionarioId() { return funcionarioId; }
    public void setFuncionarioId(String funcionarioId) { this.funcionarioId = funcionarioId; }

    public String getNomeFuncionario() { return nomeFuncionario; }
    public void setNomeFuncionario(String nomeFuncionario) { this.nomeFuncionario = nomeFuncionario; }
}

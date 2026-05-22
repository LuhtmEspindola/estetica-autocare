package com.estetica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Representa um tipo de serviço oferecido pela estética automotiva.
 * Ex.: Lavagem Simples, Lavagem Completa, Lavagem com Cera, Detalhamento.
 */
@Document(collection = "tipos_servico")
public class TipoServico {

    @Id
    private String id;

    private String nome;
    private String descricao;
    private double preco;
    private int duracaoMinutos;   // duração estimada para bloquear agenda
    private boolean ativo;
    private LocalDateTime dataCadastro;

    public TipoServico() {
        this.ativo = true;
        this.dataCadastro = LocalDateTime.now();
    }

    public TipoServico(String nome, String descricao, double preco, int duracaoMinutos) {
        this();
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.duracaoMinutos = duracaoMinutos;
    }

    public String getPrecoFormatado() {
        return String.format("R$ %.2f", preco).replace(".", ",");
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public int getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(int duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }
}

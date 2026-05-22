package com.estetica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

@Document(collection = "funcionarios")
public class Funcionario {

    @Id
    private String id;

    private String nome;
    private String cargo;        // Ex.: Lavador, Detalhador, Polidor
    private String telefone;

    @Indexed(unique = true)
    private String email;

    private boolean ativo;
    private LocalDateTime dataCadastro;

    public Funcionario() {
        this.ativo = true;
        this.dataCadastro = LocalDateTime.now();
    }

    public Funcionario(String nome, String cargo, String telefone, String email) {
        this();
        this.nome = nome;
        this.cargo = cargo;
        this.telefone = telefone;
        this.email = email;
    }

    public String getId()           { return id; }
    public void setId(String id)    { this.id = id; }

    public String getNome()               { return nome; }
    public void setNome(String nome)      { this.nome = nome; }

    public String getCargo()              { return cargo; }
    public void setCargo(String cargo)    { this.cargo = cargo; }

    public String getTelefone()           { return telefone; }
    public void setTelefone(String t)     { this.telefone = t; }

    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }

    public boolean isAtivo()              { return ativo; }
    public void setAtivo(boolean ativo)   { this.ativo = ativo; }

    public LocalDateTime getDataCadastro()            { return dataCadastro; }
    public void setDataCadastro(LocalDateTime d)      { this.dataCadastro = d; }
}

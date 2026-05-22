package com.estetica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa um cliente cadastrado no sistema.
 * Conformidade com LGPD: dados sensíveis (CPF) são armazenados,
 * mas exibidos de forma anonimizada nas listagens públicas/admin.
 * O cliente possui consentimento explícito registrado (dataConsentimento).
 */
@Document(collection = "clientes")
public class Cliente {

    @Id
    private String id;

    private String nome;

    @Indexed(unique = true)
    private String email;

    private String cpf;           // armazenado para uso interno; exibido parcialmente na UI
    private String telefone;
    private String senha;         // SHA-256 para fins acadêmicos
    private List<String> placas;  // placas dos veículos do cliente
    private boolean ativo;
    private boolean admin;
    private LocalDateTime dataCadastro;

    // ── LGPD ──────────────────────────────────────────────────────────────────
    private boolean consentimentoLgpd;          // cliente aceitou os termos
    private LocalDateTime dataConsentimento;    // quando aceitou

    public Cliente() {
        this.ativo = true;
        this.admin = false;
        this.dataCadastro = LocalDateTime.now();
        this.placas = new ArrayList<>();
    }

    public Cliente(String nome, String email, String cpf, String telefone, String senha) {
        this();
        this.nome = nome;
        this.email = email;
        this.cpf = cpf;
        this.telefone = telefone;
        this.senha = senha;
    }

    /** Retorna CPF anonimizado — ex.: ***.456.***-** — para exibição em listagens. */
    public String getCpfAnonimizado() {
        if (cpf == null || cpf.length() < 11) return "***.***.***-**";
        String digits = cpf.replaceAll("\\D", "");
        if (digits.length() < 11) return "***.***.***-**";
        return "***." + digits.substring(3, 6) + ".***-**";
    }

    /** Retorna e-mail parcialmente mascarado — ex.: jo***@gmail.com */
    public String getEmailMascarado() {
        if (email == null || !email.contains("@")) return "***";
        int at = email.indexOf('@');
        String local = email.substring(0, at);
        String domain = email.substring(at);
        if (local.length() <= 2) return "***" + domain;
        return local.substring(0, 2) + "***" + domain;
    }

    /** Retorna telefone mascarado — ex.: (11) ****-5678 */
    public String getTelefoneMascarado() {
        if (telefone == null || telefone.length() < 8) return "(XX) ****-****";
        String d = telefone.replaceAll("\\D", "");
        if (d.length() < 8) return "(XX) ****-****";
        return "(" + (d.length() >= 2 ? d.substring(0, 2) : "XX") + ") ****-" + d.substring(d.length() - 4);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public List<String> getPlacas() { return placas; }
    public void setPlacas(List<String> placas) { this.placas = placas; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDateTime dataCadastro) { this.dataCadastro = dataCadastro; }

    public boolean isConsentimentoLgpd() { return consentimentoLgpd; }
    public void setConsentimentoLgpd(boolean consentimentoLgpd) { this.consentimentoLgpd = consentimentoLgpd; }

    public LocalDateTime getDataConsentimento() { return dataConsentimento; }
    public void setDataConsentimento(LocalDateTime dataConsentimento) { this.dataConsentimento = dataConsentimento; }
}

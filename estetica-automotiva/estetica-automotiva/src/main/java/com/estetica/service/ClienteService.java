package com.estetica.service;

import com.estetica.model.Cliente;
import com.estetica.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

/**
 * Serviço responsável pela gestão de clientes.
 * Garante conformidade com LGPD: dados são tratados com finalidade específica,
 * consentimento registrado e possibilidade de exclusão definitiva.
 */
@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    // ── Autenticação ──────────────────────────────────────────────────────────

    /**
     * Autentica um cliente pelo e-mail e senha.
     * @return Optional com o cliente autenticado, ou vazio se inválido.
     */
    public Optional<Cliente> autenticar(String email, String senha) {
        return clienteRepository.findByEmail(email)
                .filter(c -> c.isAtivo() && c.getSenha().equals(hashSenha(senha)));
    }

    // ── Cadastro ──────────────────────────────────────────────────────────────

    /**
     * Cadastra um novo cliente com consentimento LGPD.
     * @throws IllegalArgumentException se e-mail ou CPF já existirem.
     */
    public Cliente cadastrar(String nome, String email, String cpf, String telefone,
                             String senha, boolean consentimentoLgpd) {
        if (!consentimentoLgpd) {
            throw new IllegalArgumentException(
                    "É necessário aceitar os termos de uso e política de privacidade (LGPD) para se cadastrar.");
        }
        if (clienteRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        String cpfLimpo = cpf.replaceAll("\\D", "");
        if (clienteRepository.existsByCpf(cpfLimpo)) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }
        Cliente cliente = new Cliente(nome, email.toLowerCase().trim(), cpfLimpo,
                telefone.replaceAll("\\D", ""), hashSenha(senha));
        cliente.setConsentimentoLgpd(true);
        cliente.setDataConsentimento(LocalDateTime.now());
        return clienteRepository.save(cliente);
    }

    // ── Leitura ───────────────────────────────────────────────────────────────

    public List<Cliente> listarClientes() {
        return clienteRepository.findByAdminFalseAndAtivoTrue();
    }

    public Optional<Cliente> buscarPorId(String id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> buscarPorEmail(String email) {
        return clienteRepository.findByEmail(email);
    }

    // ── Edição ────────────────────────────────────────────────────────────────

    /**
     * Atualiza dados editáveis do cliente (nome, telefone, placas).
     * E-mail e CPF não são alteráveis após o cadastro (base de identificação).
     */
    public Cliente atualizar(String id, String nome, String telefone, List<String> placas) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
        cliente.setNome(nome);
        cliente.setTelefone(telefone.replaceAll("\\D", ""));
        cliente.setPlacas(placas);
        return clienteRepository.save(cliente);
    }

    /**
     * Altera a senha do cliente após validar a senha atual.
     */
    public void alterarSenha(String id, String senhaAtual, String novaSenha) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
        if (!cliente.getSenha().equals(hashSenha(senhaAtual))) {
            throw new IllegalArgumentException("Senha atual incorreta.");
        }
        cliente.setSenha(hashSenha(novaSenha));
        clienteRepository.save(cliente);
    }

    // ── Exclusão (LGPD — direito ao esquecimento) ─────────────────────────────

    /**
     * Exclui definitivamente o cliente do banco de dados.
     * Conforme LGPD Art. 18, VI — direito à eliminação dos dados.
     */
    public void excluirDefinitivamente(String id) {
        if (!clienteRepository.existsById(id)) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        clienteRepository.deleteById(id);
    }

    // ── Utilitários ───────────────────────────────────────────────────────────

    public static String hashSenha(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(senha.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return senha;
        }
    }
}

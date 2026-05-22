package com.estetica.controller;

import com.estetica.model.Agendamento;
import com.estetica.model.Cliente;
import com.estetica.service.AgendamentoService;
import com.estetica.service.ClienteService;
import com.estetica.service.TipoServicoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ClienteController {

    @Autowired private ClienteService clienteService;
    @Autowired private AgendamentoService agendamentoService;
    @Autowired private TipoServicoService tipoServicoService;

    // ── Utilitário de sessão ──────────────────────────────────────────────────

    private Cliente clienteLogado(HttpSession session) {
        return (Cliente) session.getAttribute("clienteLogado");
    }

    // ── Cadastro ──────────────────────────────────────────────────────────────

    @GetMapping("/cadastro")
    public String cadastroForm() {
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@RequestParam String nome,
                            @RequestParam String email,
                            @RequestParam String cpf,
                            @RequestParam String telefone,
                            @RequestParam String senha,
                            @RequestParam(defaultValue = "false") boolean consentimentoLgpd,
                            RedirectAttributes ra) {
        try {
            clienteService.cadastrar(nome, email, cpf, telefone, senha, consentimentoLgpd);
            ra.addFlashAttribute("mensagem", "Cadastro realizado com sucesso! Faça login para continuar.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cadastro";
        }
    }

    // ── Login / Logout ────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String senha,
                        HttpSession session,
                        RedirectAttributes ra) {
        return clienteService.autenticar(email, senha)
                .map(cliente -> {
                    session.setAttribute("clienteLogado", cliente);
                    return cliente.isAdmin() ? "redirect:/admin" : "redirect:/cliente/area";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("erro", "E-mail ou senha inválidos.");
                    return "redirect:/login";
                });
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ── Área do cliente ───────────────────────────────────────────────────────

    @GetMapping("/cliente/area")
    public String areaCliente(HttpSession session, Model model) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        model.addAttribute("cliente", cliente);
        model.addAttribute("agendamentos", agendamentoService.listarPorCliente(cliente.getId()));
        model.addAttribute("servicos", tipoServicoService.listarAtivos());
        return "cliente/area";
    }

    // ── Agendamentos do cliente ────────────────────────────────────────────────

    @GetMapping("/cliente/agendamentos")
    public String meusAgendamentos(HttpSession session, Model model) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        model.addAttribute("cliente", cliente);
        model.addAttribute("agendamentos", agendamentoService.listarPorCliente(cliente.getId()));
        return "cliente/agendamentos";
    }

    @GetMapping("/cliente/agendar")
    public String formAgendar(HttpSession session, Model model,
                              @RequestParam(required = false) String data) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";

        LocalDate dataSelecionada = (data != null && !data.isBlank())
                ? LocalDate.parse(data) : LocalDate.now().plusDays(1);

        model.addAttribute("cliente", cliente);
        model.addAttribute("servicos", tipoServicoService.listarAtivos());
        model.addAttribute("dataSelecionada", dataSelecionada);
        model.addAttribute("minData", LocalDate.now().plusDays(1).toString());
        model.addAttribute("slots", agendamentoService.horariosComStatus(dataSelecionada));
        return "cliente/form-agendamento";
    }

    @PostMapping("/cliente/agendar")
    public String realizarAgendamento(@RequestParam String tipoServicoId,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                                      @RequestParam String hora,
                                      @RequestParam String placaVeiculo,
                                      @RequestParam(required = false) String observacoes,
                                      HttpSession session,
                                      RedirectAttributes ra) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        try {
            agendamentoService.agendar(cliente.getId(), tipoServicoId, data,
                    LocalTime.parse(hora), placaVeiculo, observacoes);
            ra.addFlashAttribute("mensagem", "Agendamento realizado com sucesso!");
            return "redirect:/cliente/agendamentos";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
            // Preserva a data para que os slots recarreguem corretamente
            return "redirect:/cliente/agendar?data=" + data;
        }
    }

    @GetMapping("/cliente/agendamento/{id}")
    public String detalheAgendamento(@PathVariable String id, HttpSession session, Model model) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        Agendamento ag = agendamentoService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));
        if (!ag.getClienteId().equals(cliente.getId()) && !cliente.isAdmin()) {
            throw new SecurityException("Acesso negado.");
        }
        model.addAttribute("ag", ag);
        model.addAttribute("cliente", cliente);
        return "cliente/detalhe-agendamento";
    }

    @GetMapping("/cliente/agendamento/{id}/editar")
    public String formEditar(@PathVariable String id,
                             @RequestParam(required = false) String data,
                             HttpSession session, Model model) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        Agendamento ag = agendamentoService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado."));
        if (!ag.getClienteId().equals(cliente.getId())) throw new SecurityException("Acesso negado.");
        if (!ag.podeEditar()) {
            return "redirect:/cliente/agendamento/" + id + "?erroEdicao=1";
        }
        LocalDate dataSelecionada = (data != null && !data.isBlank())
                ? LocalDate.parse(data)
                : (ag.getDataServico() != null ? ag.getDataServico() : LocalDate.now().plusDays(1));
        String minData   = LocalDate.now().plusDays(1).toString();
        String horaAtual = ag.getHoraServico() != null ? ag.getHoraServico().toString() : "";
        boolean mesmaData = ag.getDataServico() != null && dataSelecionada.equals(ag.getDataServico());
        model.addAttribute("ag", ag);
        model.addAttribute("cliente", cliente);
        model.addAttribute("dataSelecionada", dataSelecionada);
        model.addAttribute("minData", minData);
        model.addAttribute("horaAtual", horaAtual);
        model.addAttribute("mesmaData", mesmaData);
        model.addAttribute("slots", agendamentoService.horariosComStatusIgnorando(dataSelecionada, id));
        model.addAttribute("servicos", tipoServicoService.listarAtivos());
        return "cliente/editar-agendamento";
    }

    @PostMapping("/cliente/agendamento/{id}/editar")
    public String editarAgendamento(@PathVariable String id,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                                    @RequestParam(required = false) String hora,
                                    @RequestParam(required = false) String tipoServicoId,
                                    @RequestParam(required = false) String observacoes,
                                    HttpSession session, RedirectAttributes ra) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        try {
            // Se nenhum horário foi selecionado, manter o atual
            LocalTime horaFinal = (hora != null && !hora.isBlank())
                    ? LocalTime.parse(hora)
                    : agendamentoService.buscarPorId(id)
                            .orElseThrow().getHoraServico();
            agendamentoService.reagendar(id, data, horaFinal, tipoServicoId, observacoes);
            ra.addFlashAttribute("mensagem", "Agendamento atualizado!");
            return "redirect:/cliente/agendamento/" + id;
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cliente/agendamento/" + id + "/editar";
        }
    }

    @PostMapping("/cliente/agendamento/{id}/cancelar")
    public String cancelarAgendamento(@PathVariable String id,
                                      @RequestParam(required = false) String motivo,
                                      HttpSession session, RedirectAttributes ra) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        try {
            agendamentoService.cancelarPorCliente(id, cliente.getId(), motivo);
            ra.addFlashAttribute("mensagem", "Agendamento cancelado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/cliente/agendamentos";
    }

    // ── Perfil do cliente ─────────────────────────────────────────────────────

    @GetMapping("/cliente/perfil")
    public String perfil(HttpSession session, Model model) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        // Recarregar do banco para dados frescos
        clienteService.buscarPorId(cliente.getId()).ifPresent(c -> {
            session.setAttribute("clienteLogado", c);
            model.addAttribute("cliente", c);
        });
        return "cliente/perfil";
    }

    @PostMapping("/cliente/perfil")
    public String atualizarPerfil(@RequestParam String nome,
                                  @RequestParam String telefone,
                                  @RequestParam(required = false) String placasRaw,
                                  HttpSession session, RedirectAttributes ra) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        try {
            List<String> placas = (placasRaw != null && !placasRaw.isBlank())
                    ? Arrays.stream(placasRaw.split(","))
                            .map(p -> p.trim().toUpperCase())
                            .filter(p -> !p.isBlank())
                            .collect(Collectors.toList())
                    : List.of();
            Cliente atualizado = clienteService.atualizar(cliente.getId(), nome, telefone, placas);
            session.setAttribute("clienteLogado", atualizado);
            ra.addFlashAttribute("mensagem", "Perfil atualizado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/cliente/perfil";
    }

    @PostMapping("/cliente/perfil/senha")
    public String alterarSenha(@RequestParam String senhaAtual,
                               @RequestParam String novaSenha,
                               HttpSession session, RedirectAttributes ra) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        try {
            clienteService.alterarSenha(cliente.getId(), senhaAtual, novaSenha);
            ra.addFlashAttribute("mensagem", "Senha alterada com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/cliente/perfil";
    }

    @PostMapping("/cliente/excluir-conta")
    public String excluirConta(HttpSession session, RedirectAttributes ra) {
        Cliente cliente = clienteLogado(session);
        if (cliente == null) return "redirect:/login";
        try {
            clienteService.excluirDefinitivamente(cliente.getId());
            session.invalidate();
            ra.addFlashAttribute("mensagem", "Sua conta foi excluída conforme solicitado (LGPD Art. 18, VI).");
            return "redirect:/";
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/cliente/perfil";
        }
    }
}

package com.estetica.controller;

import com.estetica.model.Cliente;
import com.estetica.service.AgendamentoService;
import com.estetica.service.FuncionarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/funcionarios")
public class FuncionarioController {

    @Autowired private FuncionarioService funcionarioService;
    @Autowired private AgendamentoService agendamentoService;

    private Cliente gestorLogado(HttpSession session) {
        Cliente c = (Cliente) session.getAttribute("clienteLogado");
        if (c == null || !c.isAdmin()) throw new SecurityException("Acesso restrito ao gestor.");
        return c;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        gestorLogado(session);
        model.addAttribute("funcionarios", funcionarioService.listarTodos());
        return "admin/funcionarios";
    }

    @GetMapping("/novo")
    public String formNovo(HttpSession session) {
        gestorLogado(session);
        return "admin/funcionario-form";
    }

    @PostMapping("/novo")
    public String criar(@RequestParam String nome,
                        @RequestParam String cargo,
                        @RequestParam String telefone,
                        @RequestParam String email,
                        HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            funcionarioService.salvar(nome, cargo, telefone, email);
            ra.addFlashAttribute("mensagem", "Funcionário cadastrado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/funcionarios";
    }

    @GetMapping("/{id}/editar")
    public String formEditar(@PathVariable String id, HttpSession session, Model model) {
        gestorLogado(session);
        funcionarioService.buscarPorId(id).ifPresent(f -> model.addAttribute("funcionario", f));
        return "admin/funcionario-form";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable String id,
                         @RequestParam String nome,
                         @RequestParam String cargo,
                         @RequestParam String telefone,
                         HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            funcionarioService.atualizar(id, nome, cargo, telefone);
            ra.addFlashAttribute("mensagem", "Funcionário atualizado!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/funcionarios";
    }

    @PostMapping("/{id}/desativar")
    public String desativar(@PathVariable String id, HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        funcionarioService.desativar(id);
        ra.addFlashAttribute("mensagem", "Funcionário desativado.");
        return "redirect:/admin/funcionarios";
    }

    @PostMapping("/{id}/reativar")
    public String reativar(@PathVariable String id, HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        funcionarioService.reativar(id);
        ra.addFlashAttribute("mensagem", "Funcionário reativado.");
        return "redirect:/admin/funcionarios";
    }

    // Atribuir funcionário a um agendamento — chamado da tela de agenda
    @PostMapping("/atribuir")
    public String atribuir(@RequestParam String agendamentoId,
                           @RequestParam(required = false) String funcionarioId,
                           @RequestParam(required = false) String filtroData,
                           @RequestParam(required = false) String filtroVisao,
                           HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            agendamentoService.atribuirFuncionario(agendamentoId, funcionarioId);
            ra.addFlashAttribute("mensagem", "Funcionário atribuído ao agendamento.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        StringBuilder url = new StringBuilder("redirect:/admin/agenda");
        boolean p = false;
        if (filtroData != null && !filtroData.isBlank()) { url.append("?data=").append(filtroData); p = true; }
        if (filtroVisao != null && !filtroVisao.isBlank()) url.append(p ? "&" : "?").append("visao=").append(filtroVisao);
        return url.toString();
    }
}

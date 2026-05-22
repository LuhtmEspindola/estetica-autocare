package com.estetica.controller;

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

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private ClienteService clienteService;
    @Autowired private AgendamentoService agendamentoService;
    @Autowired private TipoServicoService tipoServicoService;
    @Autowired private com.estetica.service.FuncionarioService funcionarioService;

    private Cliente gestorLogado(HttpSession session) {
        Cliente c = (Cliente) session.getAttribute("clienteLogado");
        if (c == null || !c.isAdmin()) throw new SecurityException("Acesso restrito ao gestor.");
        return c;
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────

    @GetMapping({"", "/"})
    public String dashboard(HttpSession session, Model model) {
        gestorLogado(session);
        model.addAttribute("totalClientes", clienteService.listarClientes().size());
        model.addAttribute("totalServicos", tipoServicoService.listarAtivos().size());
        model.addAttribute("totalFuncionarios", funcionarioService.listarAtivos().size());
        model.addAttribute("pendentes", agendamentoService.totalPendentes());
        model.addAttribute("hoje", agendamentoService.totalHoje());
        model.addAttribute("concluidos", agendamentoService.totalConcluidos());
        model.addAttribute("cancelados", agendamentoService.totalCancelados());
        model.addAttribute("agendamentosHoje", agendamentoService.listarPorData(LocalDate.now()));
        return "admin/dashboard";
    }

    // ── Gestão de Clientes ────────────────────────────────────────────────────

    @GetMapping("/clientes")
    public String listarClientes(HttpSession session, Model model) {
        gestorLogado(session);
        model.addAttribute("clientes", clienteService.listarClientes());
        return "admin/clientes";
    }

    @GetMapping("/clientes/{id}")
    public String verCliente(@PathVariable String id, HttpSession session, Model model) {
        gestorLogado(session);
        clienteService.buscarPorId(id).ifPresent(c -> model.addAttribute("cliente", c));
        model.addAttribute("agendamentos", agendamentoService.listarPorCliente(id));
        return "admin/cliente-detalhe";
    }

    @PostMapping("/clientes/{id}/excluir")
    public String excluirCliente(@PathVariable String id, HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            clienteService.excluirDefinitivamente(id);
            ra.addFlashAttribute("mensagem", "Cliente excluído definitivamente (LGPD).");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/clientes";
    }

    // ── Gestão de Serviços ────────────────────────────────────────────────────

    @GetMapping("/servicos")
    public String listarServicos(HttpSession session, Model model) {
        gestorLogado(session);
        model.addAttribute("servicos", tipoServicoService.listarTodos());
        return "admin/servicos";
    }

    @GetMapping("/servicos/novo")
    public String formNovoServico(HttpSession session) {
        gestorLogado(session);
        return "admin/servico-form";
    }

    @PostMapping("/servicos/novo")
    public String criarServico(@RequestParam String nome,
                               @RequestParam String descricao,
                               @RequestParam double preco,
                               @RequestParam int duracaoMinutos,
                               HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            tipoServicoService.salvar(nome, descricao, preco, duracaoMinutos);
            ra.addFlashAttribute("mensagem", "Serviço cadastrado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/servicos";
    }

    @GetMapping("/servicos/{id}/editar")
    public String formEditarServico(@PathVariable String id, HttpSession session, Model model) {
        gestorLogado(session);
        tipoServicoService.buscarPorId(id).ifPresent(s -> model.addAttribute("servico", s));
        return "admin/servico-form";
    }

    @PostMapping("/servicos/{id}/editar")
    public String editarServico(@PathVariable String id,
                                @RequestParam String nome,
                                @RequestParam String descricao,
                                @RequestParam double preco,
                                @RequestParam int duracaoMinutos,
                                HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            tipoServicoService.atualizar(id, nome, descricao, preco, duracaoMinutos);
            ra.addFlashAttribute("mensagem", "Serviço atualizado!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/servicos";
    }

    @PostMapping("/servicos/{id}/desativar")
    public String desativarServico(@PathVariable String id, HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            tipoServicoService.desativar(id);
            ra.addFlashAttribute("mensagem", "Serviço desativado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/servicos";
    }

    @PostMapping("/servicos/{id}/reativar")
    public String reativarServico(@PathVariable String id, HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            tipoServicoService.reativar(id);
            ra.addFlashAttribute("mensagem", "Serviço reativado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/servicos";
    }

    // ── Agenda ────────────────────────────────────────────────────────────────

    @GetMapping("/agenda")
    public String agenda(HttpSession session, Model model,
                         @RequestParam(required = false) String data,
                         @RequestParam(required = false) String visao) {
        gestorLogado(session);
        LocalDate dataBase = (data != null && !data.isBlank()) ? LocalDate.parse(data) : LocalDate.now();
        String modo = (visao != null && visao.equals("semana")) ? "semana" : "dia";

        model.addAttribute("dataBase", dataBase);
        model.addAttribute("visao", modo);
        model.addAttribute("funcionarios", funcionarioService.listarAtivos());

        if (modo.equals("semana")) {
            // Inicio da semana (segunda-feira)
            LocalDate inicioSemana = dataBase.with(java.time.DayOfWeek.MONDAY);
            model.addAttribute("agendamentos", agendamentoService.listarSemana(inicioSemana));
            model.addAttribute("inicioSemana", inicioSemana);
        } else {
            model.addAttribute("agendamentos", agendamentoService.listarPorData(dataBase));
        }
        return "admin/agenda";
    }

    @PostMapping("/agendamentos/{id}/confirmar")
    public String confirmar(@PathVariable String id,
                            @RequestParam(required = false) String filtroData,
                            @RequestParam(required = false) String filtroVisao,
                            HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            agendamentoService.confirmar(id);
            ra.addFlashAttribute("mensagem", "Agendamento confirmado!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return buildAgendaRedirect(filtroData, filtroVisao);
    }

    @PostMapping("/agendamentos/{id}/concluir")
    public String concluir(@PathVariable String id,
                           @RequestParam(required = false) String filtroData,
                           @RequestParam(required = false) String filtroVisao,
                           HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            agendamentoService.concluir(id);
            ra.addFlashAttribute("mensagem", "Agendamento marcado como concluído!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return buildAgendaRedirect(filtroData, filtroVisao);
    }

    @PostMapping("/agendamentos/{id}/cancelar")
    public String cancelar(@PathVariable String id,
                           @RequestParam(required = false) String motivo,
                           @RequestParam(required = false) String filtroData,
                           @RequestParam(required = false) String filtroVisao,
                           HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            agendamentoService.cancelarPorGestor(id, motivo);
            ra.addFlashAttribute("mensagem", "Agendamento cancelado.");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return buildAgendaRedirect(filtroData, filtroVisao);
    }

    private String buildAgendaRedirect(String data, String visao) {
        StringBuilder url = new StringBuilder("redirect:/admin/agenda");
        boolean hasParam = false;
        if (data != null && !data.isBlank()) {
            url.append("?data=").append(data);
            hasParam = true;
        }
        if (visao != null && !visao.isBlank()) {
            url.append(hasParam ? "&" : "?").append("visao=").append(visao);
        }
        return url.toString();
    }

    @GetMapping("/agendamentos/{id}/reagendar")
    public String formReagendar(@PathVariable String id, HttpSession session, Model model) {
        gestorLogado(session);
        agendamentoService.buscarPorId(id).ifPresent(ag -> {
            model.addAttribute("ag", ag);
            model.addAttribute("horariosDisponiveis",
                    agendamentoService.horariosDisponiveis(ag.getDataServico()));
        });
        return "admin/reagendar";
    }

    @PostMapping("/agendamentos/{id}/reagendar")
    public String reagendar(@PathVariable String id,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                            @RequestParam String hora,
                            @RequestParam(required = false) String observacoes,
                            HttpSession session, RedirectAttributes ra) {
        gestorLogado(session);
        try {
            agendamentoService.reagendar(id, data, LocalTime.parse(hora), observacoes);
            ra.addFlashAttribute("mensagem", "Agendamento reagendado!");
        } catch (Exception e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/agenda";
    }
}

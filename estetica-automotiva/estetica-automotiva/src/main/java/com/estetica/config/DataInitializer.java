package com.estetica.config;

import com.estetica.model.Cliente;
import com.estetica.model.TipoServico;
import com.estetica.repository.ClienteRepository;
import com.estetica.repository.TipoServicoRepository;
import com.estetica.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private ClienteRepository clienteRepository;
    @Autowired private TipoServicoRepository tipoServicoRepository;

    @Override
    public void run(String... args) {

        // ── Admin padrão ──────────────────────────────────────────────────────
        if (!clienteRepository.existsByEmail("admin@estetica.com")) {
            Cliente admin = new Cliente("Gestor", "admin@estetica.com",
                    "00000000000", "11999999999", ClienteService.hashSenha("admin123"));
            admin.setAdmin(true);
            admin.setConsentimentoLgpd(true);
            admin.setDataConsentimento(LocalDateTime.now());
            clienteRepository.save(admin);
            System.out.println("[DataInitializer] Admin: admin@estetica.com / admin123");
        }

        // ── Cliente de exemplo ────────────────────────────────────────────────
        if (!clienteRepository.existsByEmail("cliente@teste.com")) {
            Cliente c = new Cliente("Carlos Mendes", "cliente@teste.com",
                    "12345678901", "11988887777", ClienteService.hashSenha("teste123"));
            c.getPlacas().add("ABC-1234");
            c.setConsentimentoLgpd(true);
            c.setDataConsentimento(LocalDateTime.now());
            clienteRepository.save(c);
            System.out.println("[DataInitializer] Cliente: cliente@teste.com / teste123");
        }

        // ── Tipos de serviço padrão ───────────────────────────────────────────
        if (tipoServicoRepository.count() == 0) {
            tipoServicoRepository.save(new TipoServico(
                    "Lavagem Simples",
                    "Lavagem externa com água pressurizada, shampoo automotivo e secagem com microfibra.",
                    49.90, 40));
            tipoServicoRepository.save(new TipoServico(
                    "Lavagem Completa",
                    "Lavagem externa + limpeza interna (aspiração, painel e vidros). Inclui aromatizador.",
                    89.90, 75));
            tipoServicoRepository.save(new TipoServico(
                    "Lavagem com Cera",
                    "Lavagem completa acrescida de aplicação de cera protetora na pintura.",
                    139.90, 120));
            tipoServicoRepository.save(new TipoServico(
                    "Detalhamento Completo",
                    "Processo minucioso de limpeza e proteção: polimento, cristalização, limpeza de motor e interior detalhado.",
                    299.90, 240));
            tipoServicoRepository.save(new TipoServico(
                    "Higienização Interna",
                    "Limpeza profunda de bancos, carpetes e teto com extratora a vapor. Remove ácaros e fungos.",
                    179.90, 150));
            System.out.println("[DataInitializer] 5 tipos de serviço inseridos.");
        }
    }
}

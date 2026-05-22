package com.estetica.controller;

import com.estetica.service.TipoServicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired private TipoServicoService tipoServicoService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("servicos", tipoServicoService.listarAtivos());
        return "index";
    }
}

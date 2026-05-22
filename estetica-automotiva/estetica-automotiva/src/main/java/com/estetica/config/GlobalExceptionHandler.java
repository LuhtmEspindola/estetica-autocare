package com.estetica.config;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SecurityException.class)
    public String handleSecurity(SecurityException ex, Model model) {
        model.addAttribute("erro", ex.getMessage());
        model.addAttribute("codigo", 403);
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model) {
        model.addAttribute("erro", "Ocorreu um erro inesperado: " + ex.getMessage());
        model.addAttribute("codigo", 500);
        return "error";
    }
}

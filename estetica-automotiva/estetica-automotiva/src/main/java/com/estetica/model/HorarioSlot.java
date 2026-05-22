package com.estetica.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa um slot de horário na agenda.
 * Usa Boolean (wrapper) para garantir compatibilidade com Thymeleaf SpEL.
 */
public class HorarioSlot {

    private final LocalTime hora;
    private final Boolean ocupado;   // wrapper Boolean garante resolução correta pelo Thymeleaf

    public HorarioSlot(LocalTime hora, boolean ocupado) {
        this.hora    = hora;
        this.ocupado = ocupado;
    }

    public LocalTime getHora()          { return hora;    }
    public Boolean   getOcupado()       { return ocupado; }   // para SpEL: slot.ocupado
    public boolean   isOcupado()        { return ocupado; }   // para Java

    public String getHoraFormatada() {
        return hora.format(DateTimeFormatter.ofPattern("HH:mm"));
    }
}

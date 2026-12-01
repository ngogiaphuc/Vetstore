package com.vetstore.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class AppointmentRequest {
    @NotNull(message = "Vui lÃ²ng chá»n thÃº cÆ°ng")
    private Long petId;

    private Long doctorId; // CÃ³ thá»ƒ Ä‘á»ƒ trá»‘ng náº¿u chá»n bÃ¡c sÄ© báº¥t ká»³

    @NotNull(message = "Vui lÃ²ng chá»n gÃ³i dá»‹ch vá»¥ khÃ¡m")
    private Long serviceId;

    @NotNull(message = "Vui lÃ²ng chá»n ngÃ y khÃ¡m")
    private LocalDate appointmentDate;

    @NotNull(message = "Vui lÃ²ng chá»n giá» khÃ¡m")
    private LocalTime appointmentTime;

    private String notes; // Triá»‡u chá»©ng bá»‡nh ban Ä‘áº§u
}



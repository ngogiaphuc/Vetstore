package com.vetstore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MedicalRecordRequest {
    @NotNull(message = "Lá»‹ch háº¹n khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private Long appointmentId;

    private String symptoms;

    @NotBlank(message = "Cháº©n Ä‘oÃ¡n khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private String diagnosis;

    private String treatment;
    private String prescription;
    private String doctorNotes;
    private LocalDate reExaminationDate;
}



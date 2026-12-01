package com.vetstore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VetServiceRequest {
    @NotBlank(message = "TÃªn dá»‹ch vá»¥ khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private String name;

    private String description;

    @NotNull(message = "GiÃ¡ dá»‹ch vá»¥ khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private BigDecimal price;

    private Integer durationMinutes = 30;

    @NotBlank(message = "PhÃ¢n loáº¡i khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private String category;

    private String imageUrl;
    private String status = "ACTIVE";
}



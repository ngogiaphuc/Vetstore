package com.vetstore.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CourtPriceRequest {

    @NotNull(message = "timeSlotId khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Schema(example = "1")
    private Long timeSlotId;

    @Min(value = 1, message = "dayOfWeek pháº£i tá»« 1 Ä‘áº¿n 7")
    @Max(value = 7, message = "dayOfWeek pháº£i tá»« 1 Ä‘áº¿n 7")
    @Schema(example = "1")
    private Integer dayOfWeek;

    @NotNull(message = "GiÃ¡ khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @DecimalMin(value = "0.00", message = "GiÃ¡ pháº£i >= 0")
    @Schema(example = "80000.00")
    private BigDecimal price;

    @Schema(type = "string", example = "2026-09-01")
    private LocalDate effectiveFrom;

    @Schema(type = "string", example = "2026-12-31")
    private LocalDate effectiveTo;
}


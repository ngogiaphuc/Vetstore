package com.vetstore.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class CourtScheduleRequest {

    @NotNull(message = "dayOfWeek khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Min(value = 1, message = "dayOfWeek pháº£i tá»« 1 Ä‘áº¿n 7")
    @Max(value = 7, message = "dayOfWeek pháº£i tá»« 1 Ä‘áº¿n 7")
    @Schema(example = "1", description = "1: Thá»© 2, 7: Chá»§ Nháº­t")
    private Integer dayOfWeek;

    @NotNull(message = "openTime khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Schema(type = "string", example = "06:00:00", description = "Giá» má»Ÿ cá»­a (HH:mm:ss)")
    private LocalTime openTime;

    @NotNull(message = "closeTime khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Schema(type = "string", example = "22:00:00", description = "Giá» Ä‘Ã³ng cá»­a (HH:mm:ss)")
    private LocalTime closeTime;

    @Schema(example = "true")
    private Boolean isActive = true;
}


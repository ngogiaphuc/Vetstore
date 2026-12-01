package com.vetstore.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourtRequest {

    @NotNull(message = "venueId khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Schema(example = "1")
    private Long venueId;

    @NotNull(message = "sportId khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Schema(example = "1")
    private Long sportId;

    @NotBlank(message = "TÃªn sÃ¢n khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Size(max = 150)
    @Schema(example = "SÃ¢n Cáº§u LÃ´ng Sá»‘ 1")
    private String name;

    @Schema(example = "SÃ¢n tháº£m PVC tiÃªu chuáº©n thi Ä‘áº¥u")
    private String description;

    @Size(max = 500)
    @Schema(example = "https://example.com/images/court1.jpg")
    private String imageUrl;

    @Size(max = 100)
    @Schema(example = "Cáº§u lÃ´ng tháº£m gá»—")
    private String courtType;

    @Schema(example = "4")
    private Integer capacity;
}


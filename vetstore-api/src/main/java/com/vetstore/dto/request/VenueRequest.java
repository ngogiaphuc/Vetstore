package com.vetstore.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalTime;

@Getter
@Setter
public class VenueRequest {

    @NotBlank(message = "TÃªn venue khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Size(max = 200)
    @Schema(example = "SÃ¢n Thá»ƒ Thao Ráº¡ch Miá»…u")
    private String name;

    @Schema(example = "Cá»¥m sÃ¢n cáº§u lÃ´ng vÃ  bÃ³ng Ä‘Ã¡ cá» nhÃ¢n táº¡o")
    private String description;

    @Size(max = 500)
    @Schema(example = "https://example.com/images/venue1.jpg")
    private String imageUrl;

    @NotBlank(message = "Äá»‹a chá»‰ khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Size(max = 255)
    @Schema(example = "1 Hoa Hoa, PhÆ°á»ng 7")
    private String address;

    @Size(max = 100)
    @Schema(example = "PhÆ°á»ng 7")
    private String ward;

    @Size(max = 100)
    @Schema(example = "PhÃº Nhuáº­n")
    private String district;

    @Size(max = 100)
    @Schema(example = "Há»“ ChÃ­ Minh")
    private String city;

    @Schema(example = "10.793")
    private BigDecimal latitude;

    @Schema(example = "106.689")
    private BigDecimal longitude;

    @Size(max = 20)
    @Schema(example = "0909123456")
    private String phone;

    @Schema(type = "string", example = "06:00:00", description = "Giá» má»Ÿ cá»­a (HH:mm:ss)")
    private LocalTime openTime;

    @Schema(type = "string", example = "22:00:00", description = "Giá» Ä‘Ã³ng cá»­a (HH:mm:ss)")
    private LocalTime closeTime;
}


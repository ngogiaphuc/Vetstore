package com.vetstore.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PetRequest {
    @NotBlank(message = "TÃªn thÃº cÆ°ng khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private String name;

    @NotBlank(message = "LoÃ i thÃº cÆ°ng khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private String species; // ChÃ³, MÃ¨o, Thá»...

    private String breed;
    private Integer age;
    private Double weight;
    private String gender;
    private String notes;
    private String imageUrl;
}



package com.vetstore.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Username khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Size(min = 4, max = 50, message = "Username pháº£i tá»« 4 Ä‘áº¿n 50 kÃ½ tá»±")
    @Pattern(
        regexp = "^[a-zA-Z0-9]+$", 
        message = "TÃªn Ä‘Äƒng nháº­p chá»‰ Ä‘Æ°á»£c chá»©a chá»¯ cÃ¡i khÃ´ng dáº¥u vÃ  sá»‘, khÃ´ng chá»©a khoáº£ng tráº¯ng hoáº·c kÃ½ tá»± Ä‘áº·c biá»‡t"
    )
    private String username;

    @NotBlank(message = "Há» tÃªn khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private String fullName;

    @NotBlank(message = "Email khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Email(message = "Email khÃ´ng há»£p lá»‡")
    private String email;

    @NotBlank(message = "Password khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    @Size(min = 8, message = "Password pháº£i cÃ³ Ã­t nháº¥t 8 kÃ½ tá»±")
    private String password;
}

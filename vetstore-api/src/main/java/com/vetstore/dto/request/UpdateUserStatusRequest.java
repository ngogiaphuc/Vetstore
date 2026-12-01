package com.vetstore.dto.request;

import com.vetstore.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserStatusRequest {

    @NotNull(message = "Status khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng")
    private UserStatus status;
}

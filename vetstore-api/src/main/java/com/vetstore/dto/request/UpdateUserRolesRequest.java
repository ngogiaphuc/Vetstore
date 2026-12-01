package com.vetstore.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UpdateUserRolesRequest {

    @NotEmpty(message = "User pháº£i cÃ³ Ã­t nháº¥t má»™t role")
    private Set<String> roles;
}

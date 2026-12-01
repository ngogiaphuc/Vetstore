package com.vetstore.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {

    @Size(
        max = 150,
        message = "Há» tÃªn khÃ´ng Ä‘Æ°á»£c vÆ°á»£t quÃ¡ 150 kÃ½ tá»±"
    )
    private String fullName;

    @Pattern(
        regexp = "^$|^\\+?[0-9]{9,15}$",
        message = "Sá»‘ Ä‘iá»‡n thoáº¡i khÃ´ng há»£p lá»‡"
    )
    private String phone;

    @Size(
        max = 20,
        message = "Giá»›i tÃ­nh khÃ´ng Ä‘Æ°á»£c vÆ°á»£t quÃ¡ 20 kÃ½ tá»±"
    )
    private String gender;

    @Past(
        message = "NgÃ y sinh pháº£i nhá» hÆ¡n ngÃ y hiá»‡n táº¡i"
    )
    private LocalDate dateOfBirth;

    @Size(
        max = 500,
        message = "Avatar URL khÃ´ng Ä‘Æ°á»£c vÆ°á»£t quÃ¡ 500 kÃ½ tá»±"
    )
    private String avatarUrl;

    @Size(
        max = 255,
        message = "Äá»‹a chá»‰ khÃ´ng Ä‘Æ°á»£c vÆ°á»£t quÃ¡ 255 kÃ½ tá»±"
    )
    private String address;

    @Size(
        max = 100,
        message = "ThÃ nh phá»‘ khÃ´ng Ä‘Æ°á»£c vÆ°á»£t quÃ¡ 100 kÃ½ tá»±"
    )
    private String city;
}

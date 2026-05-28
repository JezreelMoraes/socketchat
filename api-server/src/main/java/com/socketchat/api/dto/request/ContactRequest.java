package com.socketchat.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ContactRequest {

    public record Create(
        @NotBlank @Size(max = 50) String name,
        @NotBlank @Pattern(regexp = "^\\+?[1-9]\\d{7,14}$", message = "Número de celular inválido")
        String phoneNumber
    ) {}

}

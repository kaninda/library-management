package com.aka.library.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

public record AjouterLivreRequest(
    @NotBlank String isbn,
    @NotBlank String titre
) {
}

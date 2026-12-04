package com.aka.library.infrastructure.adapter.in.web;

import jakarta.validation.constraints.NotBlank;

public record EmprunterLivreRequest(
        @NotBlank String emprunteur
) {
}

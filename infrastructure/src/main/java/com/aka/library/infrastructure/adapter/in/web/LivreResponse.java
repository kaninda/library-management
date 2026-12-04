package com.aka.library.infrastructure.adapter.in.web;


import java.time.LocalDate;

public record LivreResponse (
        String isbn,
        String titre,
        String statut,
        String emprunteur,
        LocalDate dateEmprunt
) {

}


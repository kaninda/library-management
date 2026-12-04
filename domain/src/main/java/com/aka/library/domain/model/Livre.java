package com.aka.library.domain.model;

import com.aka.library.domain.exception.LivreNonDisponibleException;
import com.aka.library.domain.exception.LivreNonEmprunteException;
import com.aka.library.domain.exception.LivreNonRetirableException;

import java.time.LocalDate;

public class Livre {
    private final Isbn isbn;
    private final String titre;
    private StatutLivre statut;
    private String emprunteur;
    private LocalDate dateEmprunt;

    private Livre(Isbn isbn, String titre) {
        this.isbn = isbn;
        this.titre = titre;
        this.statut = StatutLivre.DISPONIBLE;
    }

    public static Livre ajouter(Isbn isbn, String titre) {
        return new Livre(isbn, titre);
    }

    public void emprunter(String emprunteur, LocalDate date) {
        if (!statut.peutEtreEmprunte()) {
            throw new LivreNonDisponibleException(
                    "Le livre " + isbn + " n'est pas disponible (statut : " + statut + ")"
            );
        }
        if (emprunteur == null || emprunteur.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'emprunteur est obligatoire");
        }
        this.statut = StatutLivre.EMPRUNTE;
        this.emprunteur = emprunteur;
        this.dateEmprunt = date;
    }

    public void rendre() {
        if (!statut.peutEtreRendu()) {
            throw new LivreNonEmprunteException(
                    "Le livre " + isbn + " ne peut pas être rendu (statut : " + statut + ")");
        }
        this.statut = StatutLivre.DISPONIBLE;
        this.emprunteur = null;
        this.dateEmprunt = null;
    }

    public void retirer() {
        if (!statut.peutEtreRetire()) {
            throw new LivreNonRetirableException(
                    "Le livre " + isbn + " ne peut pas être retiré (statut : " + statut + ")");
        }
        this.statut = StatutLivre.RETIRE;
    }

    public static Livre restaurer(
            Isbn isbn,
            String titre,
            StatutLivre statut,
            String emprunteur,
            LocalDate dateEmprunt
    ) {
        Livre livre = new Livre(isbn, titre);
        livre.statut = statut;
        livre.emprunteur = emprunteur;
        livre.dateEmprunt = dateEmprunt;
        return livre;
    }

    public Isbn getIsbn() {
        return isbn;
    }

    public String getTitre() {
        return titre;
    }

    public StatutLivre getStatut() {
        return statut;
    }

    public String getEmprunteur() {
        return emprunteur;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }
}


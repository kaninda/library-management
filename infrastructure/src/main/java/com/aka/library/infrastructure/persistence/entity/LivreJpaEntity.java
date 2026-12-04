package com.aka.library.infrastructure.persistence.entity;

import com.aka.library.domain.model.StatutLivre;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "livres")
public class LivreJpaEntity {
    @Id
    private String isbn;

    @Column(nullable = false)
    private String titre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutLivre statut;

    private String emprunteur;
    private LocalDate dateEmprunt;

    protected LivreJpaEntity() {
    }

    public LivreJpaEntity(String isbn, String titre, StatutLivre statut,
                          String emprunteur, LocalDate dateEmprunt) {
        this.isbn = isbn;
        this.titre = titre;
        this.statut = statut;
        this.emprunteur = emprunteur;
        this.dateEmprunt = dateEmprunt;
    }

    public String getIsbn()           { return isbn; }
    public String getTitre()          { return titre; }
    public StatutLivre getStatut()    { return statut; }
    public String getEmprunteur()     { return emprunteur; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
}

package com.aka.library.domain.model;

import com.aka.library.domain.exception.LivreNonDisponibleException;
import com.aka.library.domain.exception.LivreNonEmprunteException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LivreTest {

    private static final Isbn ISBN = new Isbn("9782070368228");
    private static final LocalDate AUJOURD_HUI = LocalDate.of(2026, 12, 4);

    @Test
    @DisplayName("Un livre emprunté passe au statut EMPRUNTE avec son emprunteur")
    void emprunter_un_livre_disponible() {
        // Given
        Livre livre = Livre.ajouter(ISBN, "Le Petit Prince");

        // When
        livre.emprunter("Arnaud", AUJOURD_HUI);

        // Then
        assertThat(livre.getStatut()).isEqualTo(StatutLivre.EMPRUNTE);
        assertThat(livre.getEmprunteur()).isEqualTo("Arnaud");
        assertThat(livre.getDateEmprunt()).isEqualTo(AUJOURD_HUI);
    }

    @Test
    @DisplayName("On ne peut pas emprunter un livre déjà emprunté")
    void refuse_un_double_emprunt() {
        // Given
        Livre livre = Livre.ajouter(ISBN, "Le Petit Prince");
        livre.emprunter("Arnaud", AUJOURD_HUI);

        // When / Then
        assertThatThrownBy(() -> livre.emprunter("Linda", AUJOURD_HUI))
                .isInstanceOf(LivreNonDisponibleException.class);
    }

    @Test
    @DisplayName("Le nom de l'emprunteur est obligatoire")
    void refuse_un_emprunt_sans_nom() {
        // Given
        Livre livre = Livre.ajouter(ISBN, "Le Petit Prince");

        // When / Then
        assertThatThrownBy(() -> livre.emprunter(" ", AUJOURD_HUI))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(livre.getStatut()).isEqualTo(StatutLivre.DISPONIBLE);
    }

    @Test
    @DisplayName("Rendre un livre le remet à disposition et efface l'emprunteur")
    void rendre_un_livre_emprunte() {
        // Given
        Livre livre = Livre.ajouter(ISBN, "Le Petit Prince");
        livre.emprunter("Arnaud", AUJOURD_HUI);

        // When
        livre.rendre();

        // Then
        assertThat(livre.getStatut()).isEqualTo(StatutLivre.DISPONIBLE);
        assertThat(livre.getEmprunteur()).isNull();
        assertThat(livre.getDateEmprunt()).isNull();
    }

    @Test
    @DisplayName("Un livre retiré est un état final : plus aucune action possible")
    void retire_est_un_etat_final() {
        // Given
        Livre livre = Livre.ajouter(ISBN, "Le Petit Prince");

        // When
        livre.retirer();

        // Then
        assertThatThrownBy(() -> livre.emprunter("Arnaud", AUJOURD_HUI))
                .isInstanceOf(LivreNonDisponibleException.class);
        assertThatThrownBy(livre::rendre)
                .isInstanceOf(LivreNonEmprunteException.class);
    }
}

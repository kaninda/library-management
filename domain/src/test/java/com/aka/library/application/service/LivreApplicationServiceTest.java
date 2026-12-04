package com.aka.library.application.service;

import com.aka.library.domain.exception.LivreDejaExistantException;
import com.aka.library.domain.exception.LivreIntrouvableException;
import com.aka.library.domain.model.Isbn;
import com.aka.library.domain.model.Livre;
import com.aka.library.domain.model.StatutLivre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class LivreApplicationServiceTest {

    private static final Isbn ISBN = new Isbn("9782070368228");
    private static final Clock HORLOGE_FIGEE =
            Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneId.of("Europe/Zurich"));

    private LivreApplicationService service;

    @BeforeEach
    void setUp() {
        service = new LivreApplicationService(new InMemoryLivreRepository(), HORLOGE_FIGEE);
    }

    @Test
    @DisplayName("Un livre ajouté peut être consulté")
    void ajouter_puis_consulter() {
        // Given
        service.ajouter(ISBN, "Le Petit Prince");

        // When
        Livre livre = service.consulter(ISBN);

        // Then
        assertThat(livre.getTitre()).isEqualTo("Le Petit Prince");
        assertThat(livre.getStatut()).isEqualTo(StatutLivre.DISPONIBLE);
    }

    @Test
    @DisplayName("On ne peut pas ajouter deux fois le même ISBN")
    void refuse_un_doublon() {
        // Given
        service.ajouter(ISBN, "Le Petit Prince");

        // When / Then
        assertThatThrownBy(() -> service.ajouter(ISBN, "Autre titre"))
                .isInstanceOf(LivreDejaExistantException.class);
    }

    @Test
    @DisplayName("La date d'emprunt vient de l'horloge injectée")
    void emprunter_utilise_l_horloge() {
        // Given
        service.ajouter(ISBN, "Le Petit Prince");

        // When
        service.emprunter(ISBN, "Arnaud");

        // Then
        assertThat(service.consulter(ISBN).getDateEmprunt())
                .isEqualTo(LocalDate.of(2026, 12, 4));
    }

    @Test
    @DisplayName("Consulter un livre inconnu lève LivreIntrouvableException")
    void consulter_un_livre_inconnu() {
        assertThatThrownBy(() -> service.consulter(ISBN))
                .isInstanceOf(LivreIntrouvableException.class);
    }
}

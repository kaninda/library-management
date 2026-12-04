package com.aka.library.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class IsbnTest {

    @Test
    @DisplayName("Un ISBN saisi avec des tirets est normalisé")
    void normalise_les_tirets() {
        // When : on crée un Isbn avec des tirets
        Isbn isbn = new Isbn("978-2-07-036822-8");

        // Then : la valeur stockée n'a plus de tirets
        assertThat(isbn.valeur()).isEqualTo("9782070368228");
        // ... et il est égal au même ISBN saisi sans tirets
        assertThat(isbn).isEqualTo(new Isbn("9782070368228"));
    }

    @Test
    @DisplayName("Un ISBN qui n'a pas 13 chiffres est refusé")
    void refuse_un_mauvais_format() {
        assertThatThrownBy(() -> new Isbn("12345"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Un ISBN avec une clé de contrôle fausse est refusé")
    void refuse_une_cle_fausse() {
        assertThatThrownBy(() -> new Isbn("9782070368229"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Clé de contrôle");
    }
}

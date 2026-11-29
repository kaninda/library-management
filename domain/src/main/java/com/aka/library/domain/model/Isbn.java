package com.aka.library.domain.model;

import java.util.Objects;

public record Isbn(String valeur) {

    private static final String FORMAT = "\\d{13}";

    public Isbn {
        Objects.requireNonNull(valeur, "L'ISBN est obligatoire");
        valeur = valeur.replaceAll("[-\\s]", "");
        if (!valeur.matches(FORMAT)) {
            throw new IllegalArgumentException(
                    "ISBN invalide : '" + valeur + "'. Format attendu : 13 chiffres (ex: 978-2-07-036822-8)");
        }
        if (!cleValide(valeur)) {
            throw new IllegalArgumentException("Clé de contrôle ISBN invalide : '" + valeur + "'");
        }
    }

    private static boolean cleValide(String chiffres) {
        int somme = 0;
        for (int i = 0; i < 12; i++) {
            int chiffre = Character.getNumericValue(chiffres.charAt(i));
            somme += (i % 2 == 0) ? chiffre : chiffre * 3;
        }
        int cle = (10 - somme % 10) % 10;
        return cle == Character.getNumericValue(chiffres.charAt(12));
    }

    @Override
    public String toString() {
        return valeur;
    }
}

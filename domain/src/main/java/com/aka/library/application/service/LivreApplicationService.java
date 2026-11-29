package com.aka.library.application.service;

import com.aka.library.domain.exception.LivreDejaExistantException;
import com.aka.library.domain.exception.LivreIntrouvableException;
import com.aka.library.domain.model.Isbn;
import com.aka.library.domain.model.Livre;
import com.aka.library.domain.port.in.*;
import com.aka.library.domain.port.out.LivreRepositoryPort;

import java.time.Clock;
import java.time.LocalDate;

public class LivreApplicationService implements
        AjouterLivreUseCase,
        ConsulterLivreUseCase,
        EmprunterLivreUseCase,
        RendreLivreUseCase,
        RetirerLivreUseCase {

    private final LivreRepositoryPort repository;
    private final Clock clock;

    public LivreApplicationService(LivreRepositoryPort repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Livre ajouter(Isbn isbn, String titre) {
        if (repository.existsByIsbn(isbn)) {
            throw new LivreDejaExistantException("Livre déjà existant : " + isbn);
        }
        Livre livre = Livre.ajouter(isbn, titre);
        return repository.save(livre);
    }

    @Override
    public Livre consulter(Isbn isbn) {
        return getLivre(isbn);
    }

    @Override
    public void emprunter(Isbn isbn, String emprunteur) {
        Livre livre = getLivre(isbn);
        livre.emprunter(emprunteur, LocalDate.now(clock));
        repository.save(livre);
    }

    @Override
    public void rendre(Isbn isbn) {
        Livre livre = getLivre(isbn);
        livre.rendre();
        repository.save(livre);
    }

    @Override
    public void retirer(Isbn isbn) {
        Livre livre = getLivre(isbn);
        livre.retirer();
        repository.save(livre);
    }

    private Livre getLivre(Isbn isbn) {
        return repository.findByIsbn(isbn)
                .orElseThrow(() -> new LivreIntrouvableException("Livre introuvable : " + isbn));
    }
}

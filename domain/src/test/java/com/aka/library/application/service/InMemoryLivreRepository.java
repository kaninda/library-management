package com.aka.library.application.service;

import com.aka.library.domain.model.Isbn;
import com.aka.library.domain.model.Livre;
import com.aka.library.domain.port.out.LivreRepositoryPort;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class InMemoryLivreRepository implements LivreRepositoryPort {

    private final Map<Isbn, Livre> livres = new HashMap<>();

    @Override
    public Livre save(Livre livre) {
        livres.put(livre.getIsbn(), livre);
        return livre;
    }

    @Override
    public Optional<Livre> findByIsbn(Isbn isbn) {
        return Optional.ofNullable(livres.get(isbn));
    }

    @Override
    public boolean existsByIsbn(Isbn isbn) {
        return livres.containsKey(isbn);
    }
}

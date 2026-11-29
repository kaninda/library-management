package com.aka.library.domain.port.out;

import com.aka.library.domain.model.Isbn;
import com.aka.library.domain.model.Livre;

import java.util.Optional;

public interface LivreRepositoryPort {
    Livre save(Livre livre);

    Optional<Livre> findByIsbn(Isbn isbn);

    boolean existsByIsbn(Isbn isbn);
}

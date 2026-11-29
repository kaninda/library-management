package com.aka.library.domain.port.in;

import com.aka.library.domain.model.Isbn;

public interface RendreLivreUseCase {
    void rendre(Isbn isbn);
}

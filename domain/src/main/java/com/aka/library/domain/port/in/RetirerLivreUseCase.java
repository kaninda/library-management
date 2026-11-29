package com.aka.library.domain.port.in;

import com.aka.library.domain.model.Isbn;

public interface RetirerLivreUseCase {
    void retirer(Isbn isbn);
}

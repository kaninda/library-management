package com.aka.library.domain.port.in;

import com.aka.library.domain.model.Isbn;
import com.aka.library.domain.model.Livre;

public interface AjouterLivreUseCase {
    Livre ajouter(Isbn isbn, String titre);
}

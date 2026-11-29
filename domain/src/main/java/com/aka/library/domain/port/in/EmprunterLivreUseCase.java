package com.aka.library.domain.port.in;

import com.aka.library.domain.model.Isbn;

public interface EmprunterLivreUseCase {
    void emprunter(Isbn isbn, String emprunteur);
}

package com.aka.library.infrastructure.adapter.in.web;

import com.aka.library.domain.model.Isbn;
import com.aka.library.domain.model.Livre;
import com.aka.library.domain.port.in.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/livres")
public class LivreController {

    private final AjouterLivreUseCase ajouterLivreUseCase;
    private final ConsulterLivreUseCase consulterLivreUseCase;
    private final EmprunterLivreUseCase emprunterLivreUseCase;
    private final RendreLivreUseCase rendreLivreUseCase;
    private final RetirerLivreUseCase retirerLivreUseCase;

    public LivreController(
            AjouterLivreUseCase ajouterLivreUseCase,
            ConsulterLivreUseCase consulterLivreUseCase,
            EmprunterLivreUseCase emprunterLivreUseCase,
            RendreLivreUseCase rendreLivreUseCase,
            RetirerLivreUseCase retirerLivreUseCase
    ) {
        this.ajouterLivreUseCase = ajouterLivreUseCase;
        this.consulterLivreUseCase = consulterLivreUseCase;
        this.emprunterLivreUseCase = emprunterLivreUseCase;
        this.rendreLivreUseCase = rendreLivreUseCase;
        this.retirerLivreUseCase = retirerLivreUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivreResponse ajouter(@Valid @RequestBody AjouterLivreRequest ajouterLivreRequest) {
        Livre livre = ajouterLivreUseCase.ajouter(
                new Isbn(ajouterLivreRequest.isbn()),
                ajouterLivreRequest.titre()
        );
        return toResponse(livre);
    }

    @GetMapping("/{isbn}")
    @ResponseStatus(HttpStatus.OK)
    public LivreResponse consulter(@PathVariable("isbn") String isbn) {
        Livre livre = consulterLivreUseCase.consulter(new Isbn(isbn));
        return toResponse(livre);
    }

    @PostMapping("/{isbn}/emprunt")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void emprunter(
            @PathVariable("isbn") String isbn,
            @Valid @RequestBody EmprunterLivreRequest emprunterLivreRequest

    ) {
        emprunterLivreUseCase.emprunter(new Isbn(isbn), emprunterLivreRequest.emprunteur());
    }

    @PostMapping("/{isbn}/retour")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retour(@PathVariable("isbn") String isbn) {
        rendreLivreUseCase.rendre(new Isbn(isbn));
    }

    @PostMapping("/{isbn}/retrait")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirer(@PathVariable("isbn") String isbn) {
        retirerLivreUseCase.retirer(new Isbn(isbn));
    }

    private LivreResponse toResponse(Livre livre) {
        return new LivreResponse(
                livre.getIsbn().valeur(),
                livre.getTitre(),
                livre.getStatut().name(),
                livre.getEmprunteur(),
                livre.getDateEmprunt()
        );
    }
}

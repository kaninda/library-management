package com.aka.library.infrastructure.adapter.out;

import com.aka.library.domain.model.Isbn;
import com.aka.library.domain.model.Livre;
import com.aka.library.domain.port.out.LivreRepositoryPort;
import com.aka.library.infrastructure.persistence.entity.LivreJpaEntity;
import com.aka.library.infrastructure.persistence.repository.SpringDataLivreRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaLivreRepositoryAdapter implements LivreRepositoryPort {

    private final SpringDataLivreRepository springDataLivreRepository;

    public JpaLivreRepositoryAdapter(SpringDataLivreRepository springDataLivreRepository) {
        this.springDataLivreRepository = springDataLivreRepository;
    }

    @Override
    public Livre save(Livre livre) {
        LivreJpaEntity saved = springDataLivreRepository.save(toEntity(livre));
        return toDomain(saved);
    }

    @Override
    public Optional<Livre> findByIsbn(Isbn isbn) {
        return springDataLivreRepository.findById(isbn.valeur())
                .map(this::toDomain);
    }

    @Override
    public boolean existsByIsbn(Isbn isbn) {
        return springDataLivreRepository.existsById(isbn.valeur());
    }

    private LivreJpaEntity toEntity(Livre livre) {
        return new LivreJpaEntity(
                livre.getIsbn().valeur(),
                livre.getTitre(),
                livre.getStatut(),
                livre.getEmprunteur(),
                livre.getDateEmprunt()
        );
    }

    private Livre toDomain(LivreJpaEntity livreJpaEntity) {
        return Livre.restaurer(
                new Isbn(livreJpaEntity.getIsbn()),
                livreJpaEntity.getTitre(),
                livreJpaEntity.getStatut(),
                livreJpaEntity.getEmprunteur(),
                livreJpaEntity.getDateEmprunt()
        );
    }
}

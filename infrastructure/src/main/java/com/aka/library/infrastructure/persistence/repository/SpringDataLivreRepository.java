package com.aka.library.infrastructure.persistence.repository;

import com.aka.library.infrastructure.persistence.entity.LivreJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLivreRepository
        extends JpaRepository<LivreJpaEntity, String> {

}

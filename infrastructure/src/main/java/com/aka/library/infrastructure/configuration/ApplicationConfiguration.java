package com.aka.library.infrastructure.configuration;

import com.aka.library.application.service.LivreApplicationService;
import com.aka.library.domain.port.out.LivreRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ApplicationConfiguration {

    @Bean
    public LivreApplicationService livreApplicationService(LivreRepositoryPort repository, Clock clock) {
        return new LivreApplicationService(repository, clock);
    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}


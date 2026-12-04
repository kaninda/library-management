package com.aka.library.infrastructure.adapter.in.web;

import java.time.LocalDateTime;

public record ErreurResponse(
        int statut,
        String erreur,
        String message,
        LocalDateTime horodatage
) {

}

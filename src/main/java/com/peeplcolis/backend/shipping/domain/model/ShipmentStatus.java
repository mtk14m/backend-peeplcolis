package com.peeplcolis.backend.shipping.domain.model;

public enum ShipmentStatus {
    DRAFT,              // 1. Créé, pas encore confirmé
    CONFIRMED,          // 2. Confirmé, étiquette générée
    DROPPED_OFF,        // 3. Déposé au point relais
    IN_TRANSIT,         // 4. En cours d'acheminement
    DELIVERED,          // 5. Livré
    CANCELLED           // 6. Annulé
}

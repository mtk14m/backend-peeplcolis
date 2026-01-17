package com.peeplcolis.backend.shipping.domain.model;

import java.util.Objects;

public record Parcel(
        ParcelSize size, Weight declaredWeight, String contentDescription
) {
    public Parcel{
        Objects.requireNonNull(size, "La taille du colis ne peut pas être null");
        Objects.requireNonNull(declaredWeight, "Le poids ne peut être null");

        if (declaredWeight.isGreaterThan(Weight.ofKg(size.getMaxWeightKg().doubleValue()))){
            throw new IllegalArgumentException(
                    "Le poids déclaré (" + declaredWeight.kilograms() + " kg) " +
                            "dépasse la limite autorisée pour la taille " + size +
                            " (" + size.getMaxWeightKg() + " kg)"
            );
        }
    }
}

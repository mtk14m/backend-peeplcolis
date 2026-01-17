package com.peeplcolis.backend.shipping.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;


public record Weight(BigDecimal kilograms) {

    public Weight {
        Objects.requireNonNull(kilograms, "Le poids ne peut pas être null");

        if (kilograms.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement supérieur à zéro");
        }
    }

    //Factory methods pour weight
    public static Weight ofKg(double kg){
        return new Weight(BigDecimal.valueOf(kg));
    }

    public static Weight ofGrams(int grams){
        return new Weight(BigDecimal.valueOf(grams).movePointLeft(3).setScale(3, RoundingMode.HALF_UP));
    }

    //Methodes utilitaires
    public boolean isGreaterThan(Weight other){
        if (other == null){
            throw new IllegalArgumentException("Le poids à comparer ne peut pas être null");
        }
        return this.kilograms.compareTo(other.kilograms) > 0;
    }
}

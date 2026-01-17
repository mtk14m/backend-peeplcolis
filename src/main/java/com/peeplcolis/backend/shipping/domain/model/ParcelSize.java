package com.peeplcolis.backend.shipping.domain.model;

import java.math.BigDecimal;

public enum ParcelSize {

    // Définition des standards PeeplColis
    // Format : Nom(PoidsMaxKg, LongueurCm, LargeurCm, HauteurCm)

    XS(0.25, 20, 15, 3),   // Enveloppe, Clés, Bijoux
    S(1.0,  30, 20, 10),   // T-shirt, Livre, Parfum
    M(3.0,  40, 30, 15),   // Chaussures, Manteau léger
    L(5.0,  50, 40, 25),   // Petit électro, Vêtements hiver
    XL(10.0, 60, 50, 40),  // Gros colis
    XXL(20.0, 100, 50, 50); // Volumineux


    private final BigDecimal maxWeightKg;
    private final Dimensions technicalDimensions;

    ParcelSize(double maxWeightKg, int len, int wid, int hei){
        this.maxWeightKg = BigDecimal.valueOf(maxWeightKg);
        this.technicalDimensions = new Dimensions(len, wid, hei);
    }

    public BigDecimal getMaxWeightKg() {
        return maxWeightKg;
    }

    public Dimensions getTechnicalDimensions(){
        return technicalDimensions;
    }
}

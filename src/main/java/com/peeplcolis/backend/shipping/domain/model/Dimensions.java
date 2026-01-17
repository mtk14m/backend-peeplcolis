package com.peeplcolis.backend.shipping.domain.model;

import java.math.BigDecimal;

public record Dimensions(int lenghtCm, int widthCm, int heightCm) {
    public Dimensions{
        if (lenghtCm <= 0|| widthCm <= 0 || heightCm <= 0){
            throw new IllegalArgumentException("Les dimensions doivent être positives");
        }
    }

    @Override
    public String toString(){
        return lenghtCm + "x" + widthCm + "x" + heightCm;
    }
}

package com.peeplcolis.backend.shipping.domain.model;

public record Address(String addressLine, String city, String postalCode, String country) {

    public Address{
        validateNotBlank(addressLine, "Le numero et la rue");
        validateNotBlank(city, "La ville");
        validateNotBlank(postalCode, "Le code postal");
        validateNotBlank(country, "Le pays");
    }

    private static void validateNotBlank(String value, String fieldName){
        if(value == null || value.isBlank()){
            throw new IllegalArgumentException(fieldName + " ne peut pas être null ou vide");
        }
    }
}

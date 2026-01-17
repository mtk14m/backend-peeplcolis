package com.peeplcolis.backend.shipping.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Shipment {
    private final UUID id;
    private String trackingNumber;
    private ShipmentStatus status;
    private final Parcel parcel;
    private final Address sendingPoint;
    private final Address deliveryPoint;
    private final LocalDateTime createdAt;
    private  LocalDateTime updatedAt;


    private Shipment(UUID id, String trackingNumber, ShipmentStatus status, Parcel parcel, Address sendingPoint, Address deliveryPoint, LocalDateTime createdAt, LocalDateTime updatedAt){
        this.id = Objects.requireNonNull(id);
        this.trackingNumber = trackingNumber;
        this.status =  Objects.requireNonNull(status);
        this.parcel = Objects.requireNonNull(parcel);
        this.sendingPoint = Objects.requireNonNull(sendingPoint);
        this.deliveryPoint = Objects.requireNonNull(deliveryPoint);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = updatedAt;
    }

    //Factory method
    public static Shipment create(Parcel parcel, Address sendingPoint, Address deliveryPoint){
            Objects.requireNonNull(parcel, "Le colis (parcel) ne peut être null");
            Objects.requireNonNull(sendingPoint, "L'addresse d'envoi ne peut pas être null");
            Objects.requireNonNull(deliveryPoint, "L'adresse du point de livraison ne peut être null");

            //On définit l'état de déparrt de notre object
            UUID id = UUID.randomUUID();
            String trackingNumber = null;
            ShipmentStatus status = ShipmentStatus.DRAFT;
            LocalDateTime createdAt = LocalDateTime.now();

            return new Shipment(
                    id,
                    trackingNumber,
                    status,
                    parcel,
                    sendingPoint,
                    deliveryPoint,
                    createdAt,
                    null
            );
    }

    public void confirmedOrder(String trackingNumber){
        if (this.status != ShipmentStatus.DRAFT){
            throw new IllegalStateException("La commande ne peut être confirmé que si le status est DRAFT");
        }

        if (trackingNumber == null || trackingNumber.isBlank()){
            throw new IllegalArgumentException("Le numéro de suivi ne peut être vide ou null");
        }

        this.trackingNumber = trackingNumber;
        this.status = ShipmentStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (this.status == ShipmentStatus.DROPPED_OFF
                || this.status == ShipmentStatus.IN_TRANSIT
                || this.status == ShipmentStatus.DELIVERED) {

            throw new IllegalStateException(
                    "Impossible d'annuler un colis déjà pris en charge ou livré"
            );
        }

        this.status = ShipmentStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }
}

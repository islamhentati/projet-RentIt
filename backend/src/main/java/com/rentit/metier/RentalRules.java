package com.rentit.metier;

import com.rentit.modele.entity.Rental;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Couche MÉTIER - règles de gestion de RentIt centralisées (une seule source de vérité),
 * utilisées par les endpoints SOAP (couche service) et par les services REST.
 */
public final class RentalRules {

    private RentalRules() {}

    /** Statuts d'une location qui « bloquent » le calendrier de l'objet. */
    public static final List<Rental.Status> BLOCKING_STATUSES =
            List.of(Rental.Status.PENDING, Rental.Status.ACCEPTED, Rental.Status.ACTIVE);

    /** Frais de plateforme : 10 % du sous-total. */
    public static final double SERVICE_FEE_RATE = 0.10;

    /** À partir de 7 jours, la caution est majorée de 15 %. */
    public static final long LONG_RENTAL_THRESHOLD_DAYS = 7;
    public static final double LONG_RENTAL_DEPOSIT_MULTIPLIER = 1.15;

    /** Pénalité de retard : 150 % du tarif journalier par jour de retard. */
    public static final double LATE_PENALTY_MULTIPLIER = 1.5;

    /** Nombre de jours facturés (bornes incluses, minimum 1). */
    public static long billableDays(LocalDate start, LocalDate end) {
        return Math.max(1, ChronoUnit.DAYS.between(start, end) + 1);
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

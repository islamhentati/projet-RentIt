package com.rentit.exception;

/** Conflit avec l'état actuel de la ressource (doublon, contrainte d'intégrité...). REST : 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}

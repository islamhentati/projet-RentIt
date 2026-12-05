package com.rentit.exception;

/** Le service SOAP appelé est injoignable ou a répondu par une erreur serveur. REST : 502. */
public class SoapServiceException extends RuntimeException {
    public SoapServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

package com.rentit.service.soap.endpoint;

import com.rentit.exception.BusinessRuleException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Conversion des dates xs:date reçues en SOAP ; une date invalide devient un SOAP Fault « Client ». */
final class SoapDates {

    private SoapDates() {}

    static LocalDate parse(String field, String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BusinessRuleException(
                    "Format de date invalide pour '" + field + "' (attendu : AAAA-MM-JJ) : " + value);
        }
    }
}

package com.rentit;

import com.rentit.exception.BusinessRuleException;
import com.rentit.service.soap.client.RentItSoapClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A3 - Gestion des erreurs SOAP : SOAP Faults envoyées par le serveur (validation XSD, ressource absente)
 * et traduction côté client. Nécessite MySQL + sql/rentit.sql.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class SoapFaultIntegrationTest {

    private static final String ENDPOINT = "http://localhost:8080/ws";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @Autowired
    private RentItSoapClient soapClient;

    private HttpResponse<String> post(String envelope) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(ENDPOINT))
                .header("Content-Type", "text/xml; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(envelope))
                .build();
        return HTTP.send(req, HttpResponse.BodyHandlers.ofString());
    }

    private static String envelope(String body) {
        return "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\">"
                + "<soapenv:Header/><soapenv:Body>" + body + "</soapenv:Body></soapenv:Envelope>";
    }

    @Test
    void validRequest_returns200() throws Exception {
        HttpResponse<String> r = post(envelope(
                "<av:CheckAvailabilityRequest xmlns:av=\"http://rentit.com/ws/availability\">"
                        + "<av:itemId>1</av:itemId><av:startDate>2031-01-10</av:startDate><av:endDate>2031-01-12</av:endDate>"
                        + "</av:CheckAvailabilityRequest>"));
        assertEquals(200, r.statusCode(), r.body());
        assertTrue(r.body().contains("CheckAvailabilityResponse"));
        assertTrue(r.body().contains("true"), "l'objet 1 est libre à cette date lointaine");
    }

    @Test
    void messageViolatingXsd_isRejectedWithClientFault() throws Exception {
        HttpResponse<String> r = post(envelope(
                "<av:CheckAvailabilityRequest xmlns:av=\"http://rentit.com/ws/availability\">"
                        + "<av:itemId>1</av:itemId><av:startDate>pas-une-date</av:startDate><av:endDate>2031-01-12</av:endDate>"
                        + "</av:CheckAvailabilityRequest>"));
        assertEquals(500, r.statusCode(), "SOAP 1.1 : une Fault est renvoyée avec le statut HTTP 500");
        assertTrue(r.body().contains("Fault"));
        assertTrue(r.body().contains("Client"), "faute de type Client (requête invalide)");
    }

    @Test
    void invalidEnumeration_isRejectedByXsd() throws Exception {
        HttpResponse<String> r = post(envelope(
                "<d:EvaluateDepositRequest xmlns:d=\"http://rentit.com/ws/deposit\">"
                        + "<d:itemId>1</d:itemId><d:days>3</d:days><d:action>VOLER</d:action>"
                        + "</d:EvaluateDepositRequest>"));
        assertEquals(500, r.statusCode());
        assertTrue(r.body().contains("Fault"));
    }

    @Test
    void unknownItem_returnsFaultWithBusinessMessage() throws Exception {
        HttpResponse<String> r = post(envelope(
                "<p:CalculatePricingRequest xmlns:p=\"http://rentit.com/ws/pricing\">"
                        + "<p:itemId>999999</p:itemId><p:startDate>2031-01-10</p:startDate><p:endDate>2031-01-12</p:endDate>"
                        + "</p:CalculatePricingRequest>"));
        assertEquals(500, r.statusCode());
        assertTrue(r.body().contains("Fault"));
        assertTrue(r.body().contains("introuvable"), "le message métier est repris dans la faute");
    }

    @Test
    void clientTranslatesClientFaultIntoBusinessRuleException() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> soapClient.calculatePricing(999999L, "2031-01-10", "2031-01-12"));
        assertTrue(ex.getMessage().contains("introuvable"));
    }
}

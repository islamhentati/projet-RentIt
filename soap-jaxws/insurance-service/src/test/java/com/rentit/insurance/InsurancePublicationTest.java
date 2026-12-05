package com.rentit.insurance;

import jakarta.xml.ws.Endpoint;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cycle de vie : publication réelle du service puis consultation du contrat WSDL et du XSD générés.
 */
class InsurancePublicationTest {

    private static final String ADDRESS = "http://localhost:18090/insurance-test";

    @Test
    void publishedService_exposesWsdlAndXsd() throws Exception {
        Endpoint endpoint = Endpoint.publish(ADDRESS, new InsuranceService());
        try {
            assertTrue(endpoint.isPublished());
            HttpClient http = HttpClient.newHttpClient();

            HttpResponse<String> wsdl = http.send(
                    HttpRequest.newBuilder(URI.create(ADDRESS + "?wsdl")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, wsdl.statusCode());
            assertTrue(wsdl.body().contains("InsuranceService"), "le WSDL doit nommer le portType");
            assertTrue(wsdl.body().contains("calculateQuote"), "le WSDL doit exposer l'opération calculateQuote");
            assertTrue(wsdl.body().contains("InvalidInsuranceRequestFault"), "le WSDL doit déclarer la faute");

            HttpResponse<String> xsd = http.send(
                    HttpRequest.newBuilder(URI.create(ADDRESS + "?xsd=1")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, xsd.statusCode());
            assertTrue(xsd.body().contains("InsuranceRequest"), "le XSD généré doit décrire l'objet métier");
        } finally {
            endpoint.stop();
        }
    }
}

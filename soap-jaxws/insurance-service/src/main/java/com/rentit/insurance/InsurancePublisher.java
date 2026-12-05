package com.rentit.insurance;

import jakarta.xml.ws.Endpoint;

/**
 * ÉTAPE 2 du cycle de vie : PUBLICATION.
 * Endpoint.publish démarre un mini-serveur HTTP embarqué et publie le service.
 * Le contrat est alors consultable :
 *   WSDL : http://localhost:8090/insurance?wsdl
 *   XSD  : http://localhost:8090/insurance?xsd=1
 */
public class InsurancePublisher {

    public static final String ADDRESS = "http://localhost:8090/insurance";

    public static void main(String[] args) {
        String address = args.length > 0 ? args[0] : ADDRESS;
        Endpoint endpoint = Endpoint.publish(address, new InsuranceService());
        System.out.println("Service SOAP publié : " + address);
        System.out.println("  WSDL -> " + address + "?wsdl");
        System.out.println("  XSD  -> " + address + "?xsd=1");
        System.out.println("Appuyez sur Ctrl+C pour arrêter (endpoint publié : " + endpoint.isPublished() + ").");
    }
}

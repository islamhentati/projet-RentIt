package com.rentit.insurance.client;

import com.rentit.insurance.client.generated.CoverageLevel;
import com.rentit.insurance.client.generated.InsuranceQuote;
import com.rentit.insurance.client.generated.InsuranceRequest;
import com.rentit.insurance.client.generated.InsuranceService;
import com.rentit.insurance.client.generated.InsuranceWebService;
import com.rentit.insurance.client.generated.InvalidInsuranceRequestException;

/**
 * ÉTAPES 3-4 du cycle de vie : CONSOMMATION par un client via le PROXY GÉNÉRÉ (wsimport).
 *
 * Les classes du package « generated » n'existent pas dans les sources : elles sont produites au
 * moment du build par jaxws-maven-plugin à partir du WSDL du service publié (le service doit donc
 * être démarré : voir soap-jaxws/README.md).
 *
 * Le proxy (InsuranceService) cache toute la plomberie SOAP/HTTP/XML : le client appelle des méthodes
 * Java ordinaires, et les SOAP Faults reviennent sous forme d'exceptions Java.
 */
public class InsuranceClientApp {

    public static void main(String[] args) {
        // 1) Le « service » généré lit le WSDL ; 2) getInsurancePort() fournit le proxy (stub).
        InsuranceService proxy = new InsuranceWebService().getInsurancePort();

        try {
            System.out.println("=== listCoverageLevels ===");
            for (CoverageLevel level : proxy.listCoverageLevels()) {
                System.out.println(" - " + level);
            }

            System.out.println("\n=== estimatePremium(450 EUR, 3 jours, STANDARD) ===");
            System.out.println("Prime : " + proxy.estimatePremium(450.0, 3, CoverageLevel.STANDARD) + " EUR");

            System.out.println("\n=== calculateQuote (échange d'objets métier JAXB) ===");
            InsuranceRequest request = new InsuranceRequest();
            request.setItemId(1);
            request.setDeclaredValue(450.0);
            request.setDays(3);
            request.setLevel(CoverageLevel.STANDARD);
            InsuranceQuote quote = proxy.calculateQuote(request);
            System.out.printf("Objet %d | niveau %s | %d jours | prime %.2f %s | couverture %.2f | franchise %.2f | date %s%n",
                    quote.getItemId(), quote.getLevel(), quote.getDays(), quote.getPremium(),
                    quote.getCurrency(), quote.getCoverageAmount(), quote.getDeductible(), quote.getQuoteDate());

            System.out.println("\n=== Cas d'erreur : valeur déclarée négative -> SOAP Fault ===");
            proxy.estimatePremium(-10.0, 3, CoverageLevel.BASIC);

        } catch (InvalidInsuranceRequestException fault) {
            // La SOAP Fault est devenue une exception Java typée, avec son bean de détail.
            System.out.println("SOAP Fault interceptée : [" + fault.getFaultInfo().getCode() + "] "
                    + fault.getFaultInfo().getReason());
        }
    }
}

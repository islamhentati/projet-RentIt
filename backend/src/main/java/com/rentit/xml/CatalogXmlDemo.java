package com.rentit.xml;

import org.w3c.dom.Document;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * A1 - Démonstration en ligne de commande (sans Spring, sans base de données) :
 *   1) validation XSD d'un document valide, puis d'un document volontairement invalide ;
 *   2) exécution de requêtes XPath sur le catalogue.
 *
 * Lancement : mvn -q compile exec:java -Dexec.mainClass=com.rentit.xml.CatalogXmlDemo
 * (voir README) ou directement depuis l'IDE.
 */
public class CatalogXmlDemo {

    public static void main(String[] args) throws IOException {
        CatalogXmlValidator validator = CatalogXmlValidator.fromClasspath();

        System.out.println("=== 1. Validation XSD ===");
        report(validator, "/xml/rentit-catalog.xml");
        report(validator, "/xml/rentit-catalog-invalid.xml");

        System.out.println();
        System.out.println("=== 2. Requêtes XPath sur rentit-catalog.xml ===");
        try (InputStream in = CatalogXmlDemo.class.getResourceAsStream("/xml/rentit-catalog.xml")) {
            Document doc = CatalogXPathQueries.parse(in);
            CatalogXPathQueries q = new CatalogXPathQueries(doc);
            int i = 1;
            for (Map.Entry<String, String> e : CatalogXPathQueries.DEMO_QUERIES.entrySet()) {
                System.out.printf("%n[%02d] %s%n     XPath    : %s%n     Résultat : %s%n",
                        i++, e.getKey(), e.getValue(), q.run(e.getValue()));
            }
        }
    }

    private static void report(CatalogXmlValidator validator, String resource) throws IOException {
        try (InputStream in = CatalogXmlDemo.class.getResourceAsStream(resource)) {
            List<String> errors = validator.validate(in);
            System.out.println("\n> " + resource + " : " + (errors.isEmpty() ? "VALIDE" : errors.size() + " erreur(s)"));
            errors.forEach(err -> System.out.println("   - " + err));
        }
    }
}

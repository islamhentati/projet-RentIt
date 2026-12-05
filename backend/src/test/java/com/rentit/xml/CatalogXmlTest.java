package com.rentit.xml;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A1 - XML / XSD / XPath avec JAXP. Test unitaire pur : ni Spring, ni base de données.
 */
class CatalogXmlTest {

    private static CatalogXmlValidator validator;
    private static CatalogXPathQueries xpath;

    @BeforeAll
    static void init() throws IOException {
        validator = CatalogXmlValidator.fromClasspath();
        try (InputStream in = CatalogXmlTest.class.getResourceAsStream("/xml/rentit-catalog.xml")) {
            Document doc = CatalogXPathQueries.parse(in);
            xpath = new CatalogXPathQueries(doc);
        }
    }

    // ------------------------------------------------------------------ XSD

    @Test
    void validDocument_conformsToSchema() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/xml/rentit-catalog.xml")) {
            assertEquals(List.of(), validator.validate(in));
        }
    }

    @Test
    void invalidDocument_reportsEveryViolation() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/xml/rentit-catalog-invalid.xml")) {
            String errors = String.join("\n", validator.validate(in));
            assertTrue(errors.contains("currency"), "motif de devise");
            assertTrue(errors.contains("categoryNameUnique"), "unicité du nom de catégorie");
            assertTrue(errors.contains("BROKEN"), "énumération du statut");
            assertTrue(errors.contains("-5.00"), "prix négatif");
            assertTrue(errors.contains("itemCategoryFk"), "clé étrangère vers catégorie");
            assertTrue(errors.contains("10/10/2026"), "format de date xs:date");
            assertTrue(errors.contains("'7'"), "note hors bornes");
        }
    }

    @Test
    void malformedXml_isRejectedAsFatalError() {
        List<String> errors = validator.validate("<catalog><categories></catalog>");
        assertFalse(errors.isEmpty());
        assertTrue(errors.get(0).contains("FATALE"));
    }

    // ------------------------------------------------------------------ XPath

    @Test
    void xpath_countsAndAggregates() {
        assertEquals(8, xpath.number("count(/catalog/items/item)"), 0.0);
        assertEquals(24.25, xpath.number("sum(/catalog/items/item/dailyPrice) div count(/catalog/items/item)"), 0.001);
        assertEquals(272.80, xpath.number("sum(/catalog/rentals/rental[@status='COMPLETED']/totalPrice)"), 0.001);
    }

    @Test
    void xpath_predicatesAndJoins() {
        assertEquals(List.of("Perceuse-Visseuse Sans Fil Bosch Pro", "PlayStation 5 + 2 Manettes DualSense"),
                xpath.nodes("/catalog/items/item[dailyPrice < 20]/title"));
        assertEquals(2, xpath.nodes(
                "/catalog/items/item[@categoryRef = /catalog/categories/category[name='Sport']/@id]/title").size());
        assertEquals(List.of("Sony Alpha 7 IV + Objectif 24-70mm"),
                xpath.nodes("/catalog/items/item[not(dailyPrice < ../item/dailyPrice)]/title"));
    }

    @Test
    void xpath_axesAndDateComparison() {
        assertEquals(List.of("7"), xpath.nodes("//title[starts-with(.,'Drone DJI')]/parent::item/@id"));
        assertEquals(List.of("2"),
                xpath.nodes("/catalog/rentals/rental[translate(actualReturnDate,'-','') > translate(endDate,'-','')]/@id"));
    }

    @Test
    void xpath_invalidExpression_isReported() {
        assertThrows(IllegalArgumentException.class, () -> xpath.nodes("//item[["));
    }

    @Test
    void everyDemoQueryRuns() {
        CatalogXPathQueries.DEMO_QUERIES.values().forEach(q -> assertNotNull(xpath.run(q), q));
    }
}

package com.rentit.xml;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A1 - Interrogation du catalogue XML avec XPath 1.0 (JAXP).
 * Les requêtes de démonstration couvrent : prédicats, comparaisons, fonctions
 * (count, sum, contains, translate, last, not), axes (parent, following-sibling)
 * et jointures par clé étrangère (categoryRef -> category/@id).
 */
public class CatalogXPathQueries {

    /** Requêtes de démonstration : libellé -> expression XPath. */
    public static final Map<String, String> DEMO_QUERIES = new LinkedHashMap<>();

    static {
        DEMO_QUERIES.put("Titres des objets disponibles",
                "/catalog/items/item[@status='AVAILABLE']/title");
        DEMO_QUERIES.put("Objets à moins de 20 EUR par jour",
                "/catalog/items/item[dailyPrice < 20]/title");
        DEMO_QUERIES.put("Objets situés à Paris",
                "//item[city='Paris']/title");
        DEMO_QUERIES.put("Objets de la catégorie « Sport » (jointure categoryRef -> category/@id)",
                "/catalog/items/item[@categoryRef = /catalog/categories/category[name='Sport']/@id]/title");
        DEMO_QUERIES.put("Recherche plein texte « batter » dans la description (insensible à la casse)",
                "//item[contains(translate(description,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'batter')]/title");
        DEMO_QUERIES.put("Identifiants des objets dont la caution dépasse 200 EUR",
                "/catalog/items/item[depositAmount > 200]/@id");
        DEMO_QUERIES.put("Objet le plus cher (XPath 1.0 n'a pas de max())",
                "/catalog/items/item[not(dailyPrice < ../item/dailyPrice)]/title");
        DEMO_QUERIES.put("Dernier objet du catalogue (last())",
                "/catalog/items/item[last()]/title");
        DEMO_QUERIES.put("Objet suivant la tente Quechua (axe following-sibling)",
                "//item[title='Tente Familiale 4 Places Quechua Air']/following-sibling::item[1]/title");
        DEMO_QUERIES.put("Identifiant de l'objet dont le titre est « Drone DJI… » (axe parent)",
                "//title[starts-with(.,'Drone DJI')]/parent::item/@id");
        DEMO_QUERIES.put("Locations rendues en retard (dates comparées via translate)",
                "/catalog/rentals/rental[translate(actualReturnDate,'-','') > translate(endDate,'-','')]/@id");
        DEMO_QUERIES.put("Catégories sans aucun objet (not + comparaison d'ensembles)",
                "/catalog/categories/category[not(@id = /catalog/items/item/@categoryRef)]/name");
        DEMO_QUERIES.put("Nombre d'objets (count)",
                "count(/catalog/items/item)");
        DEMO_QUERIES.put("Prix journalier moyen (sum div count)",
                "sum(/catalog/items/item/dailyPrice) div count(/catalog/items/item)");
        DEMO_QUERIES.put("Chiffre d'affaires des locations terminées (sum)",
                "sum(/catalog/rentals/rental[@status='COMPLETED']/totalPrice)");
    }

    private final Document document;
    private final XPath xpath;

    public CatalogXPathQueries(Document document) {
        this.document = document;
        XPathFactory factory = XPathFactory.newInstance();
        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        } catch (javax.xml.xpath.XPathFactoryConfigurationException e) {
            throw new IllegalStateException(e);
        }
        this.xpath = factory.newXPath();
    }

    /** Analyse un document XML (DOM) avec un parseur durci (pas de DTD ni d'entités externes). */
    public static Document parse(InputStream in) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setXIncludeAware(false);
            dbf.setExpandEntityReferences(false);
            DocumentBuilder builder = dbf.newDocumentBuilder();
            return builder.parse(new InputSource(in));
        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new IllegalArgumentException("Document XML illisible : " + e.getMessage(), e);
        }
    }

    /** Évalue une expression qui retourne un ensemble de nœuds : renvoie leur contenu texte. */
    public List<String> nodes(String expression) {
        try {
            NodeList list = (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);
            List<String> result = new ArrayList<>();
            for (int i = 0; i < list.getLength(); i++) {
                Node n = list.item(i);
                result.add(n.getTextContent().trim());
            }
            return result;
        } catch (XPathExpressionException e) {
            throw new IllegalArgumentException("Expression XPath invalide : " + expression, e);
        }
    }

    /** Évalue une expression numérique (count, sum, div...). */
    public double number(String expression) {
        try {
            return (Double) xpath.evaluate(expression, document, XPathConstants.NUMBER);
        } catch (XPathExpressionException e) {
            throw new IllegalArgumentException("Expression XPath invalide : " + expression, e);
        }
    }

    /** Exécute une requête de démonstration en choisissant le type de résultat selon la fonction utilisée. */
    public String run(String expression) {
        boolean numeric = expression.startsWith("count(") || expression.startsWith("sum(");
        if (numeric) {
            double d = number(expression);
            return d == Math.rint(d) ? String.valueOf((long) d) : String.format(java.util.Locale.ROOT, "%.2f", d);
        }
        List<String> nodes = nodes(expression);
        return nodes.isEmpty() ? "(aucun résultat)" : String.join(" | ", nodes);
    }
}

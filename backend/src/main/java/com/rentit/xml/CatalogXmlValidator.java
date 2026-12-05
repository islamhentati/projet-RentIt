package com.rentit.xml;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * A1 - Validation d'un document XML contre le schéma XSD du catalogue avec JAXP
 * (javax.xml.validation). Retourne la liste COMPLÈTE des erreurs (et non la première seulement).
 */
public class CatalogXmlValidator {

    public static final String XSD_RESOURCE = "/xml/rentit-catalog.xsd";

    private final Schema schema;

    public CatalogXmlValidator(Source xsd) throws SAXException {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        // Durcissement : le schéma est autonome, aucun accès externe n'est nécessaire.
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        this.schema = factory.newSchema(xsd);
    }

    /** Construit le validateur à partir du XSD embarqué dans le classpath. */
    public static CatalogXmlValidator fromClasspath() {
        try (InputStream in = CatalogXmlValidator.class.getResourceAsStream(XSD_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Schéma introuvable dans le classpath : " + XSD_RESOURCE);
            }
            // On lit tout le flux : le Source doit rester lisible pendant newSchema().
            String xsd = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            return new CatalogXmlValidator(new StreamSource(new StringReader(xsd)));
        } catch (IOException | SAXException e) {
            throw new IllegalStateException("Impossible de charger le schéma XSD du catalogue", e);
        }
    }

    /** @return liste des erreurs de validation (vide si le document est valide) */
    public List<String> validate(Source xml) {
        List<String> errors = new ArrayList<>();
        Validator validator = schema.newValidator();
        try {
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        } catch (SAXException ignored) {
            // propriété non supportée : on continue avec les valeurs par défaut sécurisées
        }
        validator.setErrorHandler(new ErrorHandler() {
            @Override public void warning(SAXParseException e) { errors.add(format("AVERTISSEMENT", e)); }
            @Override public void error(SAXParseException e) { errors.add(format("ERREUR", e)); }
            @Override public void fatalError(SAXParseException e) throws SAXException {
                errors.add(format("ERREUR FATALE (document mal formé)", e));
                throw e;
            }
        });
        try {
            validator.validate(xml);
        } catch (SAXException | IOException e) {
            if (errors.isEmpty()) {
                errors.add(e.getMessage());
            }
        }
        return errors;
    }

    public List<String> validate(InputStream xml) {
        return validate(new StreamSource(xml));
    }

    public List<String> validate(String xmlContent) {
        return validate(new StreamSource(new StringReader(xmlContent)));
    }

    private static String format(String level, SAXParseException e) {
        return level + " [ligne " + e.getLineNumber() + ", col " + e.getColumnNumber() + "] " + e.getMessage();
    }
}

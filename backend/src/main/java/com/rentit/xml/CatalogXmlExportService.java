package com.rentit.xml;

import com.rentit.modele.entity.Category;
import com.rentit.modele.entity.Item;
import com.rentit.modele.repository.CategoryRepository;
import com.rentit.modele.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

/**
 * Pont entre la base de données et le monde XML : exporte le catalogue public (catégories + objets)
 * en XML, puis le VALIDE contre le schéma rentit-catalog.xsd (JAXP) avant de le renvoyer.
 * Un export invalide n'est jamais livré (erreur 500 explicite).
 */
@Service
public class CatalogXmlExportService {

    private static final String XSI = "http://www.w3.org/2001/XMLSchema-instance";
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final CatalogXmlValidator validator = CatalogXmlValidator.fromClasspath();

    public CatalogXmlExportService(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public String exportCatalog() {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            Document doc = dbf.newDocumentBuilder().newDocument();

            Element root = doc.createElement("catalog");
            root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:xsi", XSI);
            root.setAttributeNS(XSI, "xsi:noNamespaceSchemaLocation", "schema.xsd");
            root.setAttribute("currency", "EUR");
            root.setAttribute("generatedAt", LocalDateTime.now().format(TS));
            doc.appendChild(root);

            Element categories = child(doc, root, "categories", null);
            List<Category> cats = categoryRepository.findAll().stream()
                    .sorted(Comparator.comparing(Category::getId)).toList();
            for (Category c : cats) {
                Element e = child(doc, categories, "category", null);
                e.setAttribute("id", String.valueOf(c.getId()));
                child(doc, e, "name", c.getName());
                if (notBlank(c.getDescription())) child(doc, e, "description", c.getDescription());
                if (notBlank(c.getIcon())) child(doc, e, "icon", c.getIcon());
            }

            Element items = child(doc, root, "items", null);
            List<Item> all = itemRepository.findAll().stream()
                    .sorted(Comparator.comparing(Item::getId)).toList();
            for (Item i : all) {
                Element e = child(doc, items, "item", null);
                e.setAttribute("id", String.valueOf(i.getId()));
                e.setAttribute("categoryRef", String.valueOf(i.getCategory().getId()));
                e.setAttribute("status", i.getStatus().name());
                child(doc, e, "title", i.getTitle());
                child(doc, e, "description", i.getDescription());
                child(doc, e, "dailyPrice", money(i.getDailyPrice()));
                child(doc, e, "depositAmount", money(i.getDepositAmount()));
                child(doc, e, "city", i.getLocation());
                child(doc, e, "imageUrl", i.getImageUrl());
                child(doc, e, "ownerName", i.getOwner().getFullName());
            }

            String xml = serialize(doc);
            List<String> errors = validator.validate(xml);
            if (!errors.isEmpty()) {
                throw new IllegalStateException("Export XML non conforme au schéma XSD : " + String.join(" ; ", errors));
            }
            return xml;
        } catch (javax.xml.parsers.ParserConfigurationException e) {
            throw new IllegalStateException("Impossible de construire le document XML", e);
        }
    }

    /** Contenu du schéma XSD (le contrat du format d'export). */
    public String schema() {
        try (InputStream in = CatalogXmlExportService.class.getResourceAsStream(CatalogXmlValidator.XSD_RESOURCE)) {
            if (in == null) throw new IllegalStateException("Schéma XSD introuvable");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // ------------------------------------------------------------------ utilitaires

    private static Element child(Document doc, Element parent, String name, String text) {
        Element e = doc.createElement(name);
        if (text != null) e.setTextContent(clean(text));
        parent.appendChild(e);
        return e;
    }

    private static String money(Double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    /** Retire les caractères interdits en XML 1.0 (saisis par erreur dans un champ texte). */
    private static String clean(String s) {
        return s.replaceAll("[^\\u0009\\u000A\\u000D\\u0020-\\uD7FF\\uE000-\\uFFFD]", "");
    }

    private static String serialize(Document doc) {
        try {
            TransformerFactory tf = TransformerFactory.newInstance();
            tf.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            tf.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
            Transformer t = tf.newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            StringWriter out = new StringWriter();
            t.transform(new DOMSource(doc), new StreamResult(out));
            return out.toString();
        } catch (javax.xml.transform.TransformerException e) {
            throw new IllegalStateException("Sérialisation XML impossible", e);
        }
    }
}

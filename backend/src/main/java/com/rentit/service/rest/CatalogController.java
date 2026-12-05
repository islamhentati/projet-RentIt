package com.rentit.service.rest;

import com.rentit.xml.CatalogXmlExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/** Service d'export XML du catalogue (A1 : XML + XSD dans l'application, pas seulement dans un exercice isolé). */
@RestController
@RequestMapping("/api/catalog")
@Tag(name = "Catalog XML Service", description = "Export XML du catalogue, validé par le schéma XSD")
public class CatalogController {

    private static final MediaType XML_UTF8 = new MediaType("application", "xml", StandardCharsets.UTF_8);

    private final CatalogXmlExportService exportService;

    public CatalogController(CatalogXmlExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/export.xml")
    @Operation(summary = "Exporter le catalogue (catégories et objets) en XML valide")
    public ResponseEntity<String> exportXml() {
        return ResponseEntity.ok().contentType(XML_UTF8).body(exportService.exportCatalog());
    }

    @GetMapping("/schema.xsd")
    @Operation(summary = "Obtenir le schéma XSD qui décrit le format d'export")
    public ResponseEntity<String> schema() {
        return ResponseEntity.ok().contentType(XML_UTF8).body(exportService.schema());
    }
}

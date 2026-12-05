package com.rentit;

import com.rentit.xml.CatalogXmlValidator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * B1/B2 - Contrat REST de bout en bout : codes HTTP, CRUD complet, cohérence des données.
 * Nécessite MySQL démarré avec sql/rentit.sql (mêmes prérequis que RentItIntegrationTest).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class RestApiContractIntegrationTest {

    private static final String BASE = "http://localhost:8080";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private record Resp(int status, String body, HttpHeaders headers) {}

    private Resp call(String method, String path, String json, String token) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE + path)).header("Accept", "application/json");
        if (token != null) b.header("Authorization", "Bearer " + token);
        if (json != null) b.header("Content-Type", "application/json");
        b.method(method, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json));
        HttpResponse<String> r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString());
        return new Resp(r.statusCode(), r.body(), r.headers());
    }

    private String login(String email) throws Exception {
        Resp r = call("POST", "/api/auth/login",
                "{\"email\":\"" + email + "\",\"password\":\"RentIt2026!\"}", null);
        assertEquals(200, r.status(), r.body());
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(r.body());
        assertTrue(m.find(), "token JWT absent de la réponse");
        return m.group(1);
    }

    private static String itemJson(String title, String status) {
        return "{\"title\":\"" + title + "\",\"description\":\"Objet de test\",\"dailyPrice\":10.5,"
                + "\"depositAmount\":50,\"location\":\"Tunis\",\"imageUrl\":\"https://exemple.org/x.png\","
                + "\"categoryId\":1" + (status == null ? "" : ",\"status\":\"" + status + "\"") + "}";
    }

    // ------------------------------------------------------------------ authentification (401 / 403)

    @Test
    void wrongPassword_returns401() throws Exception {
        Resp r = call("POST", "/api/auth/login", "{\"email\":\"sophie@rentit.fr\",\"password\":\"mauvais\"}", null);
        assertEquals(401, r.status());
        assertTrue(r.body().contains("\"message\""));
    }

    @Test
    void protectedRouteWithoutToken_returns401() throws Exception {
        assertEquals(401, call("GET", "/api/users/me", null, null).status());
        assertEquals(401, call("POST", "/api/items", itemJson("Sans token", null), null).status());
        assertEquals(401, call("GET", "/api/items/mine", null, null).status());
    }

    @Test
    void adminRouteAsSimpleUser_returns403() throws Exception {
        String token = login("sophie@rentit.fr");
        assertEquals(403, call("GET", "/api/users", null, token).status());
        assertEquals(403, call("POST", "/api/categories", "{\"name\":\"Interdit\"}", token).status());
    }

    // ------------------------------------------------------------------ lecture / erreurs (400, 404, 405)

    @Test
    void publicReads_areAccessibleWithoutToken() throws Exception {
        assertEquals(200, call("GET", "/api/items", null, null).status());
        assertEquals(200, call("GET", "/api/categories", null, null).status());
        assertEquals(200, call("GET", "/api/items/1", null, null).status());
    }

    @Test
    void unknownItem_returns404() throws Exception {
        Resp r = call("GET", "/api/items/999999", null, null);
        assertEquals(404, r.status());
        assertTrue(r.body().contains("introuvable"));
    }

    @Test
    void malformedParameter_returns400() throws Exception {
        assertEquals(400, call("GET", "/api/items/abc", null, null).status());
        assertEquals(400, call("GET", "/api/rentals/preview?itemId=1&startDate=pas-une-date&endDate=2027-01-02", null, null).status());
    }

    @Test
    void unsupportedMethod_returns405() throws Exception {
        assertEquals(405, call("PATCH", "/api/categories", "{}", login("admin@rentit.fr")).status());
    }

    // ------------------------------------------------------------------ validation des entrées (400)

    @Test
    void invalidPayloads_return400() throws Exception {
        String token = login("sophie@rentit.fr");
        assertEquals(400, call("POST", "/api/items", itemJson("", null), token).status(), "titre vide");
        assertEquals(400, call("POST", "/api/items", itemJson("Statut inconnu", "BROKEN"), token).status());
        assertEquals(400, call("POST", "/api/items", "{pas du json", token).status(), "JSON illisible");
        assertEquals(400, call("POST", "/api/auth/register",
                "{\"fullName\":\"Test\",\"email\":\"court@test.fr\",\"password\":\"123\"}", null).status(), "mot de passe trop court");
    }

    // ------------------------------------------------------------------ CRUD complet d'un objet

    @Test
    void itemCrudLifecycle_createReadUpdateDelete() throws Exception {
        String token = login("sophie@rentit.fr");
        String title = "Objet CRUD " + UUID.randomUUID().toString().substring(0, 8);

        // CREATE -> 201 + en-tête Location
        Resp created = call("POST", "/api/items", itemJson(title, null), token);
        assertEquals(201, created.status(), created.body());
        String location = created.headers().firstValue("Location").orElseThrow();
        assertTrue(location.startsWith("/api/items/"));

        // READ
        Resp read = call("GET", location, null, null);
        assertEquals(200, read.status());
        assertTrue(read.body().contains(title));

        // UPDATE (PUT) : le statut passe à MAINTENANCE
        Resp updated = call("PUT", location, itemJson(title + " (modifié)", "MAINTENANCE"), token);
        assertEquals(200, updated.status(), updated.body());
        assertTrue(updated.body().contains("MAINTENANCE"));

        // UPDATE interdit pour un autre utilisateur (403)
        assertEquals(403, call("PUT", location, itemJson("Piratage", null), login("karim@rentit.fr")).status());

        // DELETE -> 204 puis 404
        assertEquals(204, call("DELETE", location, null, token).status());
        assertEquals(404, call("GET", location, null, null).status());
    }

    // ------------------------------------------------------------------ cohérence des données (409)

    @Test
    void deleteItemWithRentalHistory_returns409() throws Exception {
        // L'objet 1 (propriétaire : Sophie) a une location terminée : sa suppression est refusée.
        Resp r = call("DELETE", "/api/items/1", null, login("sophie@rentit.fr"));
        assertEquals(409, r.status(), r.body());
        assertEquals(200, call("GET", "/api/items/1", null, null).status(), "l'objet doit toujours exister");
    }

    @Test
    void deleteCategoryStillUsed_returns409() throws Exception {
        assertEquals(409, call("DELETE", "/api/categories/1", null, login("admin@rentit.fr")).status());
    }

    @Test
    void duplicateEmail_returns409() throws Exception {
        Resp r = call("POST", "/api/auth/register",
                "{\"fullName\":\"Doublon\",\"email\":\"sophie@rentit.fr\",\"password\":\"MotDePasse123\"}", null);
        assertEquals(409, r.status());
    }

    @Test
    void duplicateCategoryName_returns409() throws Exception {
        assertEquals(409, call("POST", "/api/categories", "{\"name\":\"Sport\"}", login("admin@rentit.fr")).status());
    }

    // ------------------------------------------------------------------ CRUD complet d'un compte

    @Test
    void userLifecycle_registerThenDeleteAccount() throws Exception {
        String email = "test-" + UUID.randomUUID().toString().substring(0, 8) + "@rentit.fr";
        Resp reg = call("POST", "/api/auth/register",
                "{\"fullName\":\"Compte Jetable\",\"email\":\"" + email + "\",\"password\":\"MotDePasse123\"}", null);
        assertTrue(reg.status() == 200 || reg.status() == 201, reg.body());
        Matcher m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(reg.body());
        assertTrue(m.find());
        String token = m.group(1);

        assertEquals(200, call("GET", "/api/users/me", null, token).status());
        assertEquals(204, call("DELETE", "/api/users/me", null, token).status());
        // Le jeton est toujours « valide » cryptographiquement, mais le compte n'existe plus : 401.
        assertEquals(401, call("GET", "/api/users/me", null, token).status());
    }

    @Test
    void deleteAccountLinkedToRentals_returns409() throws Exception {
        // Karim (id 3) a loué un objet : son compte ne peut pas être supprimé.
        assertEquals(409, call("DELETE", "/api/users/me", null, login("karim@rentit.fr")).status());
    }

    // ------------------------------------------------------------------ XML dans l'application (A1)

    @Test
    void catalogExport_isValidXmlConformToXsd() throws Exception {
        Resp r = call("GET", "/api/catalog/export.xml", null, null);
        assertEquals(200, r.status(), r.body());
        assertTrue(r.headers().firstValue("Content-Type").orElse("").contains("xml"));
        assertTrue(r.body().startsWith("<?xml"));
        assertEquals(java.util.List.of(), CatalogXmlValidator.fromClasspath().validate(r.body()));

        Resp xsd = call("GET", "/api/catalog/schema.xsd", null, null);
        assertEquals(200, xsd.status());
        assertTrue(xsd.body().contains("xs:schema"));
    }

    // ------------------------------------------------------------------ prévisualisation publique

    @Test
    void rentalPreview_isPublicAndUnknownItemIs404() throws Exception {
        String start = java.time.LocalDate.now().plusDays(40).toString();
        String end = java.time.LocalDate.now().plusDays(42).toString();
        Resp ok = call("GET", "/api/rentals/preview?itemId=1&startDate=" + start + "&endDate=" + end, null, null);
        assertEquals(200, ok.status(), ok.body());
        assertTrue(ok.body().contains("totalPrice"));

        assertEquals(404, call("GET", "/api/rentals/preview?itemId=999999&startDate=" + start + "&endDate=" + end, null, null).status());
    }
}

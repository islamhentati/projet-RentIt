# RentIt - Location d'objets entre particuliers (application orientée services)

Mini-projet « Architecture SOA et services web » - LSI3 - Faculté des Sciences de Sfax (2026-2027).

RentIt met en relation des **propriétaires** qui louent du matériel (appareil photo, vélo, perceuse, tente...) et des
**locataires**. Les règles de gestion sensibles (disponibilité, validation, prix, caution, pénalité de retard) sont
isolées dans des **services SOAP** à contrat strict (WSDL/XSD) ; les ressources (objets, catégories, locations, avis,
comptes) sont exposées par un **service REST** (JSON) connecté à **MySQL** ; une **interface web React** consomme le tout.

Le schéma d'architecture, les choix technologiques, les captures de test et le lien avec les applications réparties
sont détaillés dans le **rapport PDF** livré avec le projet.

```
Interface React --HTTP/JSON--> Service REST (Spring MVC, JWT)  --> Couche métier --> JPA --> MySQL
                                        |
                                        +--SOAP/XML--> 5 services SOAP /ws (Spring-WS, WSDL + XSD + JAXB)
Service JAX-WS InsuranceService (:8090, @WebService) <-- client à proxy généré par wsimport
```

## Contenu du dépôt (correspondance avec l'énoncé)

| Dossier | Contenu | Point de l'énoncé |
|---|---|---|
| `xml/` | `rentit-catalog.xml`, `rentit-catalog.xsd`, `rentit-catalog-invalid.xml` | A1 (XML, XSD) |
| `backend/src/main/java/com/rentit/xml/` | Validation XSD + requêtes XPath (JAXP), export XML du catalogue | A1 (XPath) |
| `backend/` | Service REST (Spring MVC), 5 services SOAP (Spring-WS + WSDL + JAXB), JPA/MySQL, JWT | A2, A3, B1, B2 |
| `soap-jaxws/` | Service SOAP `@WebService` + client à proxy généré (`wsimport`) : cycle de vie complet | A3 |
| `frontend/` | Interface web React (remplace la console) | B3 |
| `sql/rentit.sql` | Création de la base + jeu de données de test | Livrable 1 |
| `tests/` | Collection Postman (46 requêtes) et enveloppes SOAP pour SoapUI | Tests REST et SOAP |

## Architecture en couches (modèle / métier / service)

Le code du backend (`backend/src/main/java/com/rentit/`) suit la séparation demandée par l'énoncé :

| Couche | Package | Contenu |
|---|---|---|
| **Modèle** | `modele.entity`, `modele.repository`, `modele.dto` | Entités JPA, dépôts Spring Data, objets de transfert |
| **Métier** | `metier` | Règles de gestion (`RentalRules`, `*BusinessService` : disponibilité, validation, prix, caution, retard) et services applicatifs (`ItemService`, `RentalService`...) |
| **Service** | `service.rest`, `service.soap` | Contrôleurs REST ; endpoints SOAP (skeleton), objets JAXB et client SOAP. Ils délèguent à la couche métier |
| Transverse | `security`, `config`, `exception`, `xml` | JWT, configuration, gestion des erreurs, XSD et XPath |

Le module `soap-jaxws/` (service JAX-WS d'assurance) est indépendant du backend : il illustre le cycle de vie complet d'un service web.

## Prérequis

Java 17+, Maven 3.9+, Node.js 18+, MySQL 8 (XAMPP ou Docker). Optionnel : SoapUI, Postman.

## Installation et lancement

### 1. Base de données

Option A - XAMPP : démarrer MySQL (port 3306, `root` sans mot de passe), puis importer le script :

```bash
mysql -u root < sql/rentit.sql
```

### 2. Backend (REST + SOAP) - http://localhost:8080

```bash
cd backend
mvn spring-boot:run
```

- Swagger UI : http://localhost:8080/swagger-ui.html (bouton **Authorize** pour coller le JWT)
- WSDL : http://localhost:8080/ws/availability.wsdl (et `validation`, `pricing`, `deposit`, `lateReturn`)
- Export XML du catalogue : http://localhost:8080/api/catalog/export.xml (schéma : `/api/catalog/schema.xsd`)

### 3. Interface web - http://localhost:5173

```bash
cd frontend
npm install
npm run dev
```

### 4. Service SOAP JAX-WS + client (cycle de vie complet)

Module `soap-jaxws` : service `InsuranceService` (devis d'assurance) écrit avec `@WebService`, `@WebMethod`, `@WebParam`, objets JAXB, `@WebFault`.

| Étape | Où / comment |
|---|---|
| 1. Exposition par annotations | `soap-jaxws/insurance-service/.../InsuranceService.java` |
| 2. Publication | lancer `InsurancePublisher` (ou `mvn compile exec:java` dans `insurance-service`) |
| 3. Contrat WSDL et XSD générés | http://localhost:8090/insurance?wsdl et http://localhost:8090/insurance?xsd=1 |
| 4. Proxy généré à partir du WSDL | dans `insurance-client` : `mvn compile` (plugin `wsimport`, **le service doit être démarré**) |
| 5. Consommation par un client | lancer `InsuranceClientApp` (`mvn exec:java` dans `insurance-client`) |
| 6. Tests et SOAP Fault | SoapUI avec `tests/soap-samples/insurance-*.xml`, `FAULT-insurance-negative-value.xml` |



## Comptes de démonstration (mot de passe : `RentIt2026!`)

| Email | Rôle |
|---|---|
| `admin@rentit.fr` | ADMIN (gestion des catégories et des comptes) |
| `sophie@rentit.fr` | USER (propriétaire de l'appareil photo, du vélo et du drone) |
| `karim@rentit.fr` | USER |
| `claire@rentit.fr` | USER |

## Démonstration XML / XSD / XPath (sans base de données)

```bash
cd backend
mvn -q compile exec:java -Dexec.mainClass=com.rentit.xml.CatalogXmlDemo
```

Affiche la validation d'un document valide et d'un document invalide (13 erreurs détaillées),
puis 15 requêtes XPath commentées. Validation en ligne de commande équivalente :
`xmllint --noout --schema xml/rentit-catalog.xsd xml/rentit-catalog.xml`.

## Tests

```bash
# Tests XML/XSD/XPath (sans base) + tests d'intégration (MySQL démarré avec sql/rentit.sql)
cd backend && mvn test

# Service JAX-WS (sans base) : logique, publication réelle, consultation du WSDL/XSD
cd soap-jaxws/insurance-service && mvn test
```

| Test | Vérifie |
|---|---|
| `CatalogXmlTest` | XSD (document valide / invalide / mal formé), XPath |
| `RentItIntegrationTest` | 5 WSDL publiés, 5 appels SOAP, scénario complet (location -> retour -> avis) |
| `SoapFaultIntegrationTest` | SOAP Faults (violation XSD, objet inconnu) et traduction côté client |
| `RestApiContractIntegrationTest` | Codes HTTP 200/201/204/400/401/403/404/405/409, CRUD complet, intégrité des données |
| `InsuranceServiceTest`, `InsurancePublicationTest` | Service JAX-WS : logique, faute, publication, WSDL/XSD |

### Tests manuels

**Postman** : importer `tests/postman/RentIt.postman_collection.json` (46 requêtes avec assertions), lancer d'abord le dossier
« 0 - Connexion », puis le *Runner* sur toute la collection. En cas d'interruption, réimporter `sql/rentit.sql` avant de relancer.

**SoapUI** : *File > New SOAP Project* avec l'un des WSDL (`http://localhost:8080/ws/pricing.wsdl`, `availability`, `validation`, `deposit`,
`lateReturn`, ou `http://localhost:8090/insurance?wsdl`), puis coller le contenu d'un fichier de `tests/soap-samples/` :

| Fichier | Opération |
|---|---|
| `availability-request.xml`, `validation-request.xml` | Disponibilité, validation d'une demande |
| `pricing-request.xml`, `deposit-request.xml`, `latereturn-request.xml` | Prix, caution, pénalité de retard |
| `insurance-calculateQuote.xml`, `insurance-estimatePremium.xml`, `insurance-listCoverageLevels.xml` | Service JAX-WS |
| `FAULT-*.xml` | Cas d'erreur : SOAP Faults (violation XSD, objet inconnu, valeur négative) |

Les services du backend s'appellent en `POST http://localhost:8080/ws` (en-tête `Content-Type: text/xml; charset=utf-8`).

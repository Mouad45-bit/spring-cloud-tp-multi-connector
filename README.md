# TP synthèse : service bancaire multi-connecteur

## Objectif

Exposer une même couche métier bancaire (clients, comptes, virements) à travers quatre API :
GraphQL, REST, SOAP et gRPC. Le projet reprend le TP GraphQL et lui ajoute les trois autres connecteurs.

## Technologies

Java 17, Spring Boot 3.1.5, Spring for GraphQL, Spring Data JPA, H2, ModelMapper, springdoc-openapi 2.2.0,
Apache CXF 4.0.3, gRPC 1.59.0, Lombok, Maven Wrapper.

## Lancement

```bash
./mvnw spring-boot:run
```

Les stubs gRPC sont générés à la compilation à partir de `src/main/resources/bank.proto`.

| API | Adresse |
|---|---|
| GraphQL | <http://localhost:8080/graphiql?path=/graphql> |
| REST (Swagger UI) | <http://localhost:8080/api/rest/docs-ui> |
| REST (OpenAPI) | <http://localhost:8080/api/rest/docs> |
| SOAP (WSDL) | <http://localhost:8080/api/soap/BankService?wsdl> |
| gRPC | `localhost:4444`, service `BankService` |
| Console H2 | <http://localhost:8080/h2>, URL JDBC `jdbc:h2:mem:testdb`, utilisateur `sa`, sans mot de passe |

## Endpoints REST

| Méthode | URL |
|---|---|
| GET | `/api/rest/customer/all` |
| GET | `/api/rest/customer?identity=A100` |
| POST | `/api/rest/customer/create` |
| PUT | `/api/rest/customer/update/{identityRef}` |
| DELETE | `/api/rest/customer/delete/{identityRef}` |
| GET | `/api/rest/bank/all` |
| GET | `/api/rest/bank?rib=RIB_1` |
| POST | `/api/rest/bank/create` |
| GET | `/api/rest/transaction?rib=...&dateFrom=...&dateTo=...` |
| POST | `/api/rest/transaction/create` |

```bash
curl "http://localhost:8080/api/rest/customer?identity=A100"
curl -X POST http://localhost:8080/api/rest/transaction/create -H "Content-Type: application/json" -d '{"ribFrom":"RIB_1","ribTo":"RIB_2","amount":100,"username":"user1"}'
curl http://localhost:8080/api/soap/BankService -H "Content-Type: text/xml" -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:p="http://soap.presentation.multiconnector.formations.ma/"><soapenv:Body><p:bankAccountByRib><rib>RIB_1</rib></p:bankAccountByRib></soapenv:Body></soapenv:Envelope>'
```

Les dates respectent le format `yyyy-MM-dd HH:mm:ss`.

## Règles métier

- L'identité et le nom d'utilisateur d'un client sont uniques.
- Un virement exige un montant positif, un solde suffisant et deux comptes ouverts.
- Un client qui possède des comptes ou des transactions ne peut pas être supprimé.

## Tests

```bash
./mvnw test
```

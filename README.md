# REST Assured API tests

[![API tests](https://github.com/Veronika181/rest-assured-api-tests/actions/workflows/api-tests.yml/badge.svg)](https://github.com/Veronika181/rest-assured-api-tests/actions/workflows/api-tests.yml)

![Allure report: 19 tests, 100 % passed](docs/images/allure-report.png)

Automated API tests for [Restful Booker](https://restful-booker.herokuapp.com/apidoc/index.html), a public practice API for hotel bookings with token authentication. Written in **Java 21** with **REST Assured**, **TestNG**, **AssertJ**, **Allure** and **Maven**.

📊 **Latest test report:** [veronika181.github.io/rest-assured-api-tests](https://veronika181.github.io/rest-assured-api-tests/) (Allure, published by CI after every run on `main`)

## What it covers

| Area | Tests |
|---|---|
| Health check | API is up (`/ping`) |
| Authentication | valid credentials return a token; wrong password, unknown user and empty credentials are rejected (data provider) |
| CRUD | create → read, full update (PUT), partial update (PATCH), delete → 404 |
| Contract | response matches a JSON Schema |
| Search | filter by name finds the new booking; filter without a match returns an empty list |
| Security | PUT, PATCH and DELETE without a token or with an invalid token return 403 and leave the data unchanged |

## Design

```
src/test/java/cz/veronika/api/
  config/ApiConfig.java        # base URI and credentials from system properties
  client/BookingClient.java    # domain methods over REST Assured, shared request spec
  model/                       # Java records mapped by Jackson
  data/BookingFactory.java     # unique test data per test
  tests/                       # TestNG tests, parallel by class
src/test/resources/schemas/    # JSON Schema for contract checks
.github/workflows/api-tests.yml  # CI on push, PR and weekly schedule; publishes the Allure report
```

- **Client layer** keeps HTTP details out of the tests, so a test reads as a scenario.
- **Records + Jackson** turn responses into typed objects compared with AssertJ.
- **Independent tests**: each test creates its own booking with a unique name, so classes run in parallel; bookings are deleted after each class.
- **Readable failures**: request and response are logged only when an assertion fails, and every request/response pair is attached to the Allure report.
- **API quirks are documented in the tests**: `/ping` and `DELETE` return 201, bad credentials return 200 with a reason, and the API rejects REST Assured's default multi-value `Accept` header with 418.

## Run locally

Requires JDK 21+ and Maven.

```bash
mvn test                                   # against the public API
mvn test -DbaseUri=http://localhost:3001   # against a local Restful Booker
```

```bash
mvn allure:report                          # HTML report in target/site/allure-maven-plugin
```

## Related

- [selenium-java-edalnice](https://github.com/Veronika181/selenium-java-edalnice): UI tests in Selenium + Java + TestNG
- [Portfolio](https://veronika181.github.io/)

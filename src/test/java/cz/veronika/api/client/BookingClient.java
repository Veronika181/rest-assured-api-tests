package cz.veronika.api.client;

import static io.restassured.RestAssured.given;

import cz.veronika.api.config.ApiConfig;
import cz.veronika.api.model.AuthRequest;
import cz.veronika.api.model.Booking;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/**
 * Tenká vrstva nad REST Assured: testy volají metody s názvy podle domény,
 * ne holé HTTP požadavky. Vrací Response, aby si test sám ověřil stav i tělo.
 */
public class BookingClient {

    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(ApiConfig.baseUri())
            .setContentType(ContentType.JSON)
            // Restful Booker odmítne (418) výchozí Accept od REST Assured se seznamem typů.
            .setAccept("application/json")
            // Při selhání ověření se do výstupu vypíše celý požadavek i odpověď.
            .setConfig(RestAssured.config().logConfig(
                    LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
            // Do Allure reportu se ke každému kroku přiloží požadavek a odpověď.
            .addFilter(new AllureRestAssured())
            .build();

    private RequestSpecification request() {
        return given().spec(spec);
    }

    public Response ping() {
        return request().get("/ping");
    }

    public Response createToken(String username, String password) {
        return request().body(new AuthRequest(username, password)).post("/auth");
    }

    public String token() {
        return createToken(ApiConfig.username(), ApiConfig.password())
                .then().statusCode(200)
                .extract().path("token");
    }

    public Response create(Booking booking) {
        return request().body(booking).post("/booking");
    }

    public Response get(int id) {
        return request().get("/booking/{id}", id);
    }

    public Response findIds(Map<String, ?> filters) {
        return request().queryParams(filters).get("/booking");
    }

    public Response update(int id, Booking booking, String token) {
        return withToken(token).body(booking).put("/booking/{id}", id);
    }

    public Response partialUpdate(int id, Map<String, ?> changes, String token) {
        return withToken(token).body(changes).patch("/booking/{id}", id);
    }

    public Response delete(int id, String token) {
        return withToken(token).delete("/booking/{id}", id);
    }

    private RequestSpecification withToken(String token) {
        RequestSpecification request = request();
        return token == null ? request : request.cookie("token", token);
    }
}

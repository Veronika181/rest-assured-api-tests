package cz.veronika.api.tests;

import org.testng.annotations.Test;

public class HealthCheckTest extends BaseApiTest {

    @Test(description = "API běží")
    public void pingReturnsCreated() {
        // Restful Booker na /ping záměrně vrací 201, ne 200.
        client.ping().then().statusCode(201);
    }
}

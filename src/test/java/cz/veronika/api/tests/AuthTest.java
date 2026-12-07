package cz.veronika.api.tests;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;

import cz.veronika.api.config.ApiConfig;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AuthTest extends BaseApiTest {

    @Test(description = "Platné údaje vrátí token")
    public void validCredentialsReturnToken() {
        client.createToken(ApiConfig.username(), ApiConfig.password())
                .then()
                .statusCode(200)
                .body("token", matchesPattern("[a-f0-9]{15}"));
    }

    @DataProvider(name = "badCredentials")
    public Object[][] badCredentials() {
        return new Object[][] {
                {ApiConfig.username(), "wrong-password"},
                {"unknown-user", ApiConfig.password()},
                {"", ""},
        };
    }

    @Test(dataProvider = "badCredentials", description = "Neplatné údaje token nevrátí")
    public void badCredentialsAreRejected(String username, String password) {
        // API odpoví 200 s důvodem v těle, proto ověřujeme hlavně tělo.
        client.createToken(username, password)
                .then()
                .statusCode(200)
                .body("token", nullValue())
                .body("reason", equalTo("Bad credentials"));
    }
}

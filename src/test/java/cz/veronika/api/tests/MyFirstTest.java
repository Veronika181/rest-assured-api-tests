package cz.veronika.api.tests;

import static org.hamcrest.Matchers.equalTo;

import cz.veronika.api.data.BookingFactory;
import cz.veronika.api.model.Booking;
import org.testng.annotations.Test;

/*
 * MŮJ PRVNÍ TEST
 * Vytvoří rezervaci, načte ji přes GET a ověří jméno a cenu.
 * Spuštění:  mvn test -Dtest=MyFirstTest
 * Hotovo, když uvidíš:  Tests run: 1, Failures: 0  a  BUILD SUCCESS
 */
public class MyFirstTest extends BaseApiTest {

    @Test(description = "GET vrátí rezervaci se stejným jménem a cenou")
    public void getReturnsSameNameAndPrice() {
        // 1. připrav data: hotová testovací rezervace
        Booking booking = BookingFactory.validBooking();

        // 2. vytvoř ji v API a zapamatuj si její ID
        int id = createBooking(booking).bookingid();

        // 3. načti ji a zkontroluj odpověď
        client.get(id)                                         // mezera 1: ID rezervace z kroku 2
                .then()
                .statusCode(200)                               // mezera 2: úspěšný GET vrací 200 OK
                .body("firstname", equalTo(booking.firstname()))     // mezera 3: jméno, které jsme poslali
                .body("totalprice", equalTo(booking.totalprice()))    // mezera 4: cena, kterou jsme poslali
                .body("lastname", equalTo(booking.lastname()));       // navíc: příjmení, které jsme poslali
    }

    /*
     * MŮJ DRUHÝ TEST: negativní
     * Rezervace s ID 0 neexistuje, takže GET musí vrátit 404 a text "Not Found".
     * Spuštění:  mvn test -Dtest=MyFirstTest
     * Hotovo, když uvidíš:  Tests run: 2, Failures: 0  a  BUILD SUCCESS
     */
    @Test(description = "Neexistující rezervace vrátí 404 Not Found")   // mezera 1: popis testu česky
    public void nonexistentBookingReturns404() {
        int id = 0;                               // mezera 2: ID, které neexistuje

        client.get(id)
                .then()
                .statusCode(404)                  // mezera 3: kód pro "nenalezeno"
                .body(equalTo("Not Found"));      // mezera 4: text, který API vrátí v těle odpovědi
    }
}

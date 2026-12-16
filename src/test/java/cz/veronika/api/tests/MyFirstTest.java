package cz.veronika.api.tests;

import static org.hamcrest.Matchers.equalTo;

import cz.veronika.api.data.BookingFactory;
import cz.veronika.api.model.Booking;
import java.util.Map;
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

    /*
     * MŮJ TŘETÍ TEST: úprava rezervace přes PUT
     * Vytvoří rezervaci, změní jí cenu přes PUT (potřebuje token) a ověří,
     * že nová cena platí v odpovědi i při dalším GET.
     * Mezery jsou doplněné, nápověda zůstala v komentářích vpravo.
     * Spuštění:  mvn test -Dtest=MyFirstTest
     * Hotovo, když uvidíš:  Tests run: 3, Failures: 0  a  BUILD SUCCESS
     */
    @Test(description = "PUT změní cenu rezervace")
    public void putChangesPrice() {
        // 1. vytvoř rezervaci
        Booking booking = BookingFactory.validBooking();
        int id = createBooking(booking).bookingid();

        // 2. připrav stejnou rezervaci s novou cenou
        int newPrice = 999;                                          // mezera 1: libovolné kladné číslo, např. 999
        Booking changed = BookingFactory.withPrice(booking, newPrice);

        // 3. PUT potřebuje přihlášení: získej token
        String token = client.token();                                 // mezera 2: metoda klienta, která vrátí token

        // 4. pošli PUT a zkontroluj odpověď
        client.update(id, changed, token)
                .then()
                .statusCode(200)                                     // mezera 3: úspěšný PUT vrací stejný kód jako úspěšný GET
                .body("totalprice", equalTo(newPrice));                  // mezera 4: cena, kterou jsi poslala v kroku 2

        // 5. načti rezervaci znovu: změna se musí opravdu uložit
        client.get(id)
                .then()
                .statusCode(200)
                .body("totalprice", equalTo(newPrice))
                .body("firstname", equalTo(booking.firstname()));         // mezera 5: jméno se změnit nemělo
    }

    /*
     * MŮJ ČTVRTÝ TEST: smazání rezervace přes DELETE
     * Vytvoří rezervaci, smaže ji (potřebuje token) a ověří, že už neexistuje.
     * Mezery jsou doplněné, nápověda zůstala v komentářích vpravo.
     * Spuštění:  mvn test -Dtest=MyFirstTest
     * Hotovo, když uvidíš:  Tests run: 4, Failures: 0  a  BUILD SUCCESS
     */
    @Test(description = "Smazaná rezervace už neexistuje")
    public void deletedBookingIsGone() {
        // 1. vytvoř rezervaci
        int id = createBooking(BookingFactory.validBooking()).bookingid();

        // 2. mazání potřebuje přihlášení: získej token
        String token = client.token();                  // mezera 1: stejná metoda jako ve třetím testu

        // 3. smaž rezervaci
        client.delete(id, token)                           // mezera 2: metoda klienta pro DELETE
                .then()
                .statusCode(201);                       // mezera 3: Restful Booker po smazání vrací 201 Created (zvláštnost tohoto API)

        // 4. rezervaci jsme smazali sami, úklid po testu ji už mazat nemusí
        forget(id);                                        // mezera 4: metoda z BaseApiTest, která rezervaci vyřadí z úklidu

        // 5. GET na smazanou rezervaci musí vrátit "nenalezeno"
        client.get(id)
                .then()
                .statusCode(404);                       // mezera 5: stejný kód jako v druhém testu
    }

    /*
     * MŮJ PÁTÝ TEST: částečná úprava přes PATCH
     * PATCH pošle jen to, co se mění (tady jméno). Ostatní údaje musí zůstat stejné.
     * Mezery jsou doplněné, nápověda zůstala v komentářích vpravo.
     * Spuštění:  mvn test -Dtest=MyFirstTest
     * Hotovo, když uvidíš:  Tests run: 5, Failures: 0  a  BUILD SUCCESS
     */
    @Test(description = "PATCH změní jen jméno, ostatní zůstane")
    public void patchChangesOnlyFirstname() {
        // 1. vytvoř rezervaci
        Booking booking = BookingFactory.validBooking();
        int id = createBooking(booking).bookingid();

        // 2. připrav změnu: jen jedno pole
        Map<String, String> changes = Map.of("firstname", "Veronika");    // mezera 1: název pole se jménem (stejný jako v body("...") v prvním testu)

        // 3. pošli PATCH s tokenem
        client.partialUpdate(id, changes, client.token())                     // mezera 2: metoda klienta pro PATCH (v BookingClient se jmenuje "částečná úprava" anglicky)
                .then()
                .statusCode(200)                                     // mezera 3: úspěšná úprava vrací stejný kód jako PUT
                .body("firstname", equalTo("Veronika"))                  // mezera 4: nové jméno z kroku 2
                .body("lastname", equalTo(booking.lastname()))           // mezera 5: příjmení se změnit nemělo
                .body("totalprice", equalTo(booking.totalprice())); // cena taky zůstala
    }

    /*
     * MŮJ ŠESTÝ TEST: bezpečnost, úprava bez přihlášení
     * Kdo nemá token, nesmí rezervaci změnit. API musí vrátit 403 Forbidden
     * a rezervace musí zůstat beze změny.
     * Mezery jsou doplněné, nápověda zůstala v komentářích vpravo.
     * Spuštění:  mvn test -Dtest=MyFirstTest
     * Hotovo, když uvidíš:  Tests run: 6, Failures: 0  a  BUILD SUCCESS
     */
    @Test(description = "PUT bez tokenu vrátí 403 a nic nezmění")
    public void putWithoutTokenIsForbidden() {
        // 1. vytvoř rezervaci
        Booking booking = BookingFactory.validBooking();
        int id = createBooking(booking).bookingid();

        // 2. zkus změnit cenu BEZ tokenu
        Booking changed = BookingFactory.withPrice(booking, 1);
        client.update(id, changed, null)                 // mezera 1: hodnota, která v Javě znamená "nic" (žádný token)
                .then()
                .statusCode(403);                       // mezera 2: kód pro "zakázáno" (Forbidden)

        // 3. ověř, že se rezervace opravdu nezměnila
        client.get(id)
                .then()
                .statusCode(200)
                .body("totalprice", equalTo(booking.totalprice()));   // mezera 3: PŮVODNÍ cena (metoda záznamu Booking)
    }
}

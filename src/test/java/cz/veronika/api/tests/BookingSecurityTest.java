package cz.veronika.api.tests;

import static org.assertj.core.api.Assertions.assertThat;

import cz.veronika.api.data.BookingFactory;
import cz.veronika.api.model.Booking;
import java.util.Map;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Změny bez platného tokenu musí API odmítnout a data nechat beze změny. */
public class BookingSecurityTest extends BaseApiTest {

    @DataProvider(name = "invalidTokens")
    public Object[][] invalidTokens() {
        return new Object[][] {{null}, {"invalid-token"}};
    }

    @Test(dataProvider = "invalidTokens", description = "PUT bez platného tokenu vrátí 403")
    public void updateWithoutValidTokenIsForbidden(String token) {
        Booking original = BookingFactory.validBooking();
        int id = createBooking(original).bookingid();

        client.update(id, BookingFactory.withPrice(original, 1), token).then().statusCode(403);
        assertUnchanged(id, original);
    }

    @Test(dataProvider = "invalidTokens", description = "PATCH bez platného tokenu vrátí 403")
    public void partialUpdateWithoutValidTokenIsForbidden(String token) {
        Booking original = BookingFactory.validBooking();
        int id = createBooking(original).bookingid();

        client.partialUpdate(id, Map.of("totalprice", 1), token).then().statusCode(403);
        assertUnchanged(id, original);
    }

    @Test(dataProvider = "invalidTokens", description = "DELETE bez platného tokenu vrátí 403")
    public void deleteWithoutValidTokenIsForbidden(String token) {
        Booking original = BookingFactory.validBooking();
        int id = createBooking(original).bookingid();

        client.delete(id, token).then().statusCode(403);
        assertUnchanged(id, original);
    }

    @Test(description = "Neexistující rezervace vrátí 404")
    public void unknownBookingReturnsNotFound() {
        client.get(Integer.MAX_VALUE).then().statusCode(404);
    }

    private void assertUnchanged(int id, Booking expected) {
        Booking stored = client.get(id).then().statusCode(200).extract().as(Booking.class);
        assertThat(stored).isEqualTo(expected);
    }
}

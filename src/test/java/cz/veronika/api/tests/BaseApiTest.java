package cz.veronika.api.tests;

import cz.veronika.api.client.BookingClient;
import cz.veronika.api.model.Booking;
import cz.veronika.api.model.CreatedBooking;
import java.util.ArrayList;
import java.util.List;
import org.testng.annotations.AfterClass;

/**
 * Společný základ testů. Rezervace vytvořené přes {@link #createBooking(Booking)}
 * se po doběhnutí třídy smažou, aby testy po sobě nenechávaly data ve sdíleném API.
 */
public abstract class BaseApiTest {

    protected final BookingClient client = new BookingClient();
    private final List<Integer> createdIds = new ArrayList<>();

    protected CreatedBooking createBooking(Booking booking) {
        CreatedBooking created = client.create(booking)
                .then().statusCode(200)
                .extract().as(CreatedBooking.class);
        createdIds.add(created.bookingid());
        return created;
    }

    /** Test, který rezervaci smaže sám, ji tímto vyřadí z úklidu. */
    protected void forget(int id) {
        createdIds.remove(Integer.valueOf(id));
    }

    @AfterClass(alwaysRun = true)
    public void deleteCreatedBookings() {
        if (createdIds.isEmpty()) {
            return;
        }
        String token = client.token();
        createdIds.forEach(id -> client.delete(id, token));
        createdIds.clear();
    }
}

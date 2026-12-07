package cz.veronika.api.tests;

import static org.assertj.core.api.Assertions.assertThat;

import cz.veronika.api.data.BookingFactory;
import cz.veronika.api.model.Booking;
import java.util.List;
import java.util.Map;
import org.testng.annotations.Test;

public class BookingSearchTest extends BaseApiTest {

    @Test(description = "Filtr podle jména najde právě vytvořenou rezervaci")
    public void filterByNameFindsBooking() {
        Booking booking = BookingFactory.validBooking();
        int id = createBooking(booking).bookingid();

        List<Integer> ids = client.findIds(Map.of(
                        "firstname", booking.firstname(),
                        "lastname", booking.lastname()))
                .then().statusCode(200)
                .extract().jsonPath().getList("bookingid", Integer.class);

        assertThat(ids).containsExactly(id);
    }

    @Test(description = "Filtr bez shody vrátí prázdný seznam")
    public void filterWithoutMatchReturnsEmptyList() {
        List<Integer> ids = client.findIds(Map.of("lastname", "Nobody-" + System.nanoTime()))
                .then().statusCode(200)
                .extract().jsonPath().getList("bookingid", Integer.class);

        assertThat(ids).isEmpty();
    }
}

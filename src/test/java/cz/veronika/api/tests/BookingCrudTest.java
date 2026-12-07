package cz.veronika.api.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import cz.veronika.api.data.BookingFactory;
import cz.veronika.api.model.Booking;
import cz.veronika.api.model.CreatedBooking;
import java.util.Map;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/** Celý životní cyklus rezervace: vytvoření, čtení, úprava, částečná úprava, smazání. */
public class BookingCrudTest extends BaseApiTest {

    private String token;

    @BeforeClass
    public void authenticate() {
        token = client.token();
    }

    @Test(description = "Vytvořená rezervace se vrátí se stejnými údaji")
    public void createdBookingCanBeRead() {
        Booking booking = BookingFactory.validBooking();
        CreatedBooking created = createBooking(booking);

        assertThat(created.bookingid()).isPositive();
        assertThat(created.booking()).isEqualTo(booking);

        Booking stored = client.get(created.bookingid())
                .then().statusCode(200)
                .extract().as(Booking.class);
        assertThat(stored).isEqualTo(booking);
    }

    @Test(description = "Odpověď odpovídá JSON schématu rezervace")
    public void bookingMatchesJsonSchema() {
        int id = createBooking(BookingFactory.validBooking()).bookingid();

        client.get(id)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
    }

    @Test(description = "PUT přepíše celou rezervaci")
    public void updateReplacesBooking() {
        Booking original = BookingFactory.validBooking();
        int id = createBooking(original).bookingid();
        Booking changed = BookingFactory.withPrice(original, 2990);

        Booking updated = client.update(id, changed, token)
                .then().statusCode(200)
                .extract().as(Booking.class);

        assertThat(updated).isEqualTo(changed);
        assertThat(client.get(id).as(Booking.class).totalprice()).isEqualTo(2990);
    }

    @Test(description = "PATCH změní jen zadaná pole")
    public void partialUpdateChangesOnlyGivenFields() {
        Booking original = BookingFactory.validBooking();
        int id = createBooking(original).bookingid();

        Booking patched = client.partialUpdate(id, Map.of("additionalneeds", "Late checkout"), token)
                .then().statusCode(200)
                .extract().as(Booking.class);

        assertThat(patched.additionalneeds()).isEqualTo("Late checkout");
        assertThat(patched)
                .usingRecursiveComparison()
                .ignoringFields("additionalneeds")
                .isEqualTo(original);
    }

    @Test(description = "Smazaná rezervace už neexistuje")
    public void deletedBookingIsGone() {
        int id = createBooking(BookingFactory.validBooking()).bookingid();

        // Restful Booker vrací po smazání 201 Created.
        client.delete(id, token).then().statusCode(201);
        forget(id);

        client.get(id).then().statusCode(404);
    }
}

package cz.veronika.api.data;

import cz.veronika.api.model.Booking;
import cz.veronika.api.model.BookingDates;
import java.time.LocalDate;
import java.util.UUID;

/** Testovací data. Jedinečné příjmení umožňuje najít právě tu rezervaci, kterou test vytvořil. */
public final class BookingFactory {

    private BookingFactory() {
    }

    public static Booking validBooking() {
        LocalDate checkin = LocalDate.now().plusDays(30);
        return new Booking(
                "Veronika",
                "Test-" + UUID.randomUUID().toString().substring(0, 8),
                1500,
                true,
                new BookingDates(checkin.toString(), checkin.plusDays(3).toString()),
                "Breakfast");
    }

    public static Booking withPrice(Booking booking, int price) {
        return new Booking(booking.firstname(), booking.lastname(), price, booking.depositpaid(),
                booking.bookingdates(), booking.additionalneeds());
    }
}

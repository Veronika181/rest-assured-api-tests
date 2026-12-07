package cz.veronika.api.model;

/** Odpověď na POST /booking. */
public record CreatedBooking(int bookingid, Booking booking) {
}

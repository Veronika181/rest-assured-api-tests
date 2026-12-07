package cz.veronika.api.model;

/** Data ve formátu yyyy-MM-dd, přesně jak je posílá API. */
public record BookingDates(String checkin, String checkout) {
}

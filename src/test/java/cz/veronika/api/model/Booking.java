package cz.veronika.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Rezervace tak, jak ji API přijímá i vrací. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Booking(
        String firstname,
        String lastname,
        Integer totalprice,
        Boolean depositpaid,
        BookingDates bookingdates,
        String additionalneeds) {
}

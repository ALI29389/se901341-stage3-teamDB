import model.Booking;
import org.junit.Before;
import org.junit.Test;
import service.BookingService;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.fail;

// TC-04 (FR-4, NFR-4): modify or cancel a booking
public class TC04_ModifyCancelTest {

    private SampleData data;
    private BookingService bookingService;
    private LocalDate tomorrow = LocalDate.now().plusDays(1);
    private int aliBooking;

    @Before
    public void setUp() throws Exception {
        data = new SampleData();
        bookingService = new BookingService(data.bookings, data.pitches, data.slots);
        aliBooking = bookingService.bookPitch(data.ali, 2, 4, tomorrow); // Pitch 2 at 7 PM
    }

    @Test
    public void modifyToAFreeHour() throws Exception {
        bookingService.modifyBooking(data.ali, aliBooking, tomorrow, 6); // move to 9 PM
        Booking b = data.bookings.getById(aliBooking);
        assertEquals(6, b.getSlotId());
        assertEquals("Confirmed", b.getStatus());
        System.out.println("TC-04 Pass: booking moved from 7 PM to 9 PM");
    }

    @Test
    public void modifyToABookedHourIsRejected() throws Exception {
        bookingService.bookPitch(data.omar, 2, 6, tomorrow); // omar takes 9 PM
        try {
            bookingService.modifyBooking(data.ali, aliBooking, tomorrow, 6);
            fail("should be rejected");
        } catch (IllegalArgumentException e) {
            assertEquals(4, data.bookings.getById(aliBooking).getSlotId()); // nothing changed
            System.out.println("TC-04 Pass: move to a booked hour -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void cancelMakesTheHourFreeAgain() throws Exception {
        bookingService.cancelBooking(data.ali, aliBooking);
        assertEquals("Cancelled", data.bookings.getById(aliBooking).getStatus());
        assertFalse(data.bookings.isTaken(2, 4, tomorrow, 0));
        System.out.println("TC-04 Pass: booking cancelled, 7 PM on Pitch 2 is free again");
    }

    @Test
    public void playerCanNotCancelSomeoneElsesBooking() throws Exception {
        try {
            bookingService.cancelBooking(data.omar, aliBooking);
            fail("should be rejected");
        } catch (SecurityException e) {
            assertEquals("Confirmed", data.bookings.getById(aliBooking).getStatus());
            System.out.println("TC-04 Pass: omar tries to cancel ali's booking -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void bookingAfterItsTimeCanNotBeCancelled() throws Exception {
        // an old booking from yesterday
        int oldBooking = data.bookings.add(new Booking(0, data.ali.getUserId(), 1, 1,
                LocalDate.now().minusDays(1), "Confirmed"));
        try {
            bookingService.cancelBooking(data.ali, oldBooking);
            fail("should be rejected");
        } catch (IllegalArgumentException e) {
            System.out.println("TC-04 Pass: cancel yesterday's booking -> \"" + e.getMessage() + "\"");
        }
    }
}

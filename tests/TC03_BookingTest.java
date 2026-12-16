import model.Booking;
import org.junit.Before;
import org.junit.Test;
import service.BookingService;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

// TC-03 (FR-3, NFR-4, NFR-5): book a pitch for one hour
public class TC03_BookingTest {

    private SampleData data;
    private BookingService bookingService;
    private LocalDate tomorrow = LocalDate.now().plusDays(1);

    @Before
    public void setUp() {
        data = new SampleData();
        bookingService = new BookingService(data.bookings, data.pitches, data.slots);
    }

    @Test
    public void bookFreeHourIsSaved() throws Exception {
        int bookingNo = bookingService.bookPitch(data.ali, 1, 5, tomorrow); // Pitch 1 at 8 PM
        Booking saved = data.bookings.getById(bookingNo);
        assertNotNull(saved);
        assertEquals("Confirmed", saved.getStatus());
        System.out.println("TC-03 Pass: free hour booked -> Booking No. " + bookingNo + " is Confirmed");
    }

    @Test
    public void sameHourCanNotBeBookedTwice() throws Exception {
        bookingService.bookPitch(data.ali, 1, 5, tomorrow);
        try {
            bookingService.bookPitch(data.omar, 1, 5, tomorrow);
            fail("double booking should be blocked");
        } catch (IllegalArgumentException e) {
            assertEquals("Sorry, this hour is already booked", e.getMessage());
            System.out.println("TC-03 Pass: same hour again -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void bookingInThePastIsRejected() throws Exception {
        try {
            bookingService.bookPitch(data.ali, 1, 1, LocalDate.now().minusDays(1));
            fail("past booking should be rejected");
        } catch (IllegalArgumentException e) {
            System.out.println("TC-03 Pass: yesterday -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void pitchUnderMaintenanceCanNotBeBooked() throws Exception {
        try {
            bookingService.bookPitch(data.ali, 4, 1, tomorrow); // Pitch 4 is Maintenance
            fail("maintenance pitch should be rejected");
        } catch (IllegalArgumentException e) {
            assertEquals("This pitch is under maintenance", e.getMessage());
            System.out.println("TC-03 Pass: Pitch 4 -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void adminCanNotBookAPitch() throws Exception {
        try {
            bookingService.bookPitch(data.admin, 1, 1, tomorrow);
            fail("only players can book");
        } catch (SecurityException e) {
            System.out.println("TC-03 Pass: admin tries to book -> \"" + e.getMessage() + "\"");
        }
    }
}

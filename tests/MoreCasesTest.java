import org.junit.Before;
import org.junit.Test;
import service.AdminService;
import service.BookingService;
import service.PitchService;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

// more test cases for the final version (Stage 4)
public class MoreCasesTest {

    private SampleData data;
    private BookingService bookingService;
    private PitchService pitchService;
    private AdminService adminService;
    private LocalDate tomorrow = LocalDate.now().plusDays(1);

    @Before
    public void setUp() {
        data = new SampleData();
        bookingService = new BookingService(data.bookings, data.pitches, data.slots);
        pitchService = new PitchService(data.pitches, data.slots, data.bookings);
        adminService = new AdminService(data.pitches, data.bookings);
    }

    // TC-04 / TC-05: the admin can cancel the booking of any player
    @Test
    public void adminCanCancelAPlayersBooking() throws Exception {
        int id = bookingService.bookPitch(data.ali, 1, 3, tomorrow);
        bookingService.cancelBooking(data.admin, id);
        assertEquals("Cancelled", data.bookings.getById(id).getStatus());
        System.out.println("TC-04 Pass: admin cancelled ali's booking");
    }

    // TC-04: a booking can't be moved to a time in the past
    @Test
    public void modifyToThePastIsRejected() throws Exception {
        int id = bookingService.bookPitch(data.ali, 1, 3, tomorrow);
        try {
            bookingService.modifyBooking(data.ali, id, LocalDate.now().minusDays(1), 3);
            fail("should be rejected");
        } catch (IllegalArgumentException e) {
            assertEquals(tomorrow, data.bookings.getById(id).getBookingDate()); // nothing changed
            System.out.println("TC-04 Pass: move to yesterday -> \"" + e.getMessage() + "\"");
        }
    }

    // TC-04 (NFR-3): a player can't modify the booking of another player
    @Test
    public void playerCanNotModifySomeoneElsesBooking() throws Exception {
        int id = bookingService.bookPitch(data.ali, 1, 3, tomorrow);
        try {
            bookingService.modifyBooking(data.omar, id, tomorrow, 5);
            fail("should be rejected");
        } catch (SecurityException e) {
            assertEquals(3, data.bookings.getById(id).getSlotId());
            System.out.println("TC-04 Pass: omar tries to modify ali's booking -> \"" + e.getMessage() + "\"");
        }
    }

    // TC-04: a cancelled booking can't be cancelled again
    @Test
    public void cancelledBookingCanNotBeCancelledAgain() throws Exception {
        int id = bookingService.bookPitch(data.ali, 2, 2, tomorrow);
        bookingService.cancelBooking(data.ali, id);
        try {
            bookingService.cancelBooking(data.ali, id);
            fail("should be rejected");
        } catch (IllegalArgumentException e) {
            System.out.println("TC-04 Pass: cancel again -> \"" + e.getMessage() + "\"");
        }
    }

    // TC-05 (NFR-5): two pitches can't have the same name
    @Test
    public void samePitchNameIsRejected() throws Exception {
        try {
            adminService.addPitch(data.admin, "Pitch 1", "Indoor", "20", "Available");
            fail("should be rejected");
        } catch (IllegalArgumentException e) {
            assertEquals(4, data.pitches.getAll().size());
            System.out.println("TC-05 Pass: add \"Pitch 1\" again -> \"" + e.getMessage() + "\"");
        }
    }

    // TC-02 (NFR-5): a wrong pitch type in the search is rejected
    @Test
    public void wrongPitchTypeIsRejected() throws Exception {
        try {
            pitchService.searchPitches("Grass");
            fail("should be rejected");
        } catch (IllegalArgumentException e) {
            System.out.println("TC-02 Pass: type \"Grass\" -> \"" + e.getMessage() + "\"");
        }
    }
}

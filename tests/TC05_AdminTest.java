import model.Booking;
import model.Pitch;
import org.junit.Before;
import org.junit.Test;
import service.AdminService;
import service.BookingService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

// TC-05 (FR-5, NFR-3, NFR-5): the admin manages the pitches and sees the report
public class TC05_AdminTest {

    private SampleData data;
    private AdminService adminService;
    private BookingService bookingService;
    private LocalDate tomorrow = LocalDate.now().plusDays(1);

    @Before
    public void setUp() {
        data = new SampleData();
        adminService = new AdminService(data.pitches, data.bookings);
        bookingService = new BookingService(data.bookings, data.pitches, data.slots);
    }

    @Test
    public void adminAddsANewPitch() throws Exception {
        int id = adminService.addPitch(data.admin, "Pitch 5", "Outdoor", "25", "Available");
        Pitch p = data.pitches.getById(id);
        assertEquals("Pitch 5", p.getPitchName());
        assertEquals(5, adminService.getAllPitches(data.admin).size());
        System.out.println("TC-05 Pass: admin added Pitch 5 (25 JD)");
    }

    @Test
    public void wrongPriceIsRejected() throws Exception {
        try {
            adminService.addPitch(data.admin, "Pitch 5", "Outdoor", "-10", "Available");
            fail("negative price should be rejected");
        } catch (IllegalArgumentException e) {
            assertEquals(4, data.pitches.getAll().size()); // nothing was added
            System.out.println("TC-05 Pass: price -10 -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void adminEditsAPitch() throws Exception {
        adminService.updatePitch(data.admin, 1, "Pitch 1", "Outdoor", "40", "Maintenance");
        Pitch p = data.pitches.getById(1);
        assertEquals(40, p.getPricePerHour(), 0.001);
        assertEquals("Maintenance", p.getStatus());
        System.out.println("TC-05 Pass: Pitch 1 changed to 40 JD and Maintenance");
    }

    @Test
    public void adminDeletesAPitchWithoutBookings() throws Exception {
        adminService.deletePitch(data.admin, 3);
        assertNull(data.pitches.getById(3));
        System.out.println("TC-05 Pass: Pitch 3 deleted");
    }

    @Test
    public void pitchWithBookingsCanNotBeDeleted() throws Exception {
        bookingService.bookPitch(data.ali, 1, 1, tomorrow);
        try {
            adminService.deletePitch(data.admin, 1);
            fail("should be rejected");
        } catch (IllegalArgumentException e) {
            System.out.println("TC-05 Pass: delete Pitch 1 -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void playerCanNotUseAdminActions() throws Exception {
        try {
            adminService.addPitch(data.ali, "Pitch 9", "Indoor", "20", "Available");
            fail("player should be blocked");
        } catch (SecurityException e) {
            assertEquals(4, data.pitches.getAll().size());
            System.out.println("TC-05 Pass: player tries admin action -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void reportShowsTheRealBookings() throws Exception {
        bookingService.bookPitch(data.ali, 1, 1, tomorrow);    // 30 JD
        bookingService.bookPitch(data.omar, 3, 2, tomorrow);   // 35 JD
        int third = bookingService.bookPitch(data.omar, 2, 3, tomorrow);
        bookingService.cancelBooking(data.admin, third);       // the admin cancels it

        List<Booking> report = adminService.getReport(data.admin, tomorrow);
        assertEquals(3, report.size());
        assertEquals(2, AdminService.countStatus(report, "Confirmed"));
        assertEquals(1, AdminService.countStatus(report, "Cancelled"));
        assertEquals(65.0, AdminService.totalIncome(report), 0.001);
        System.out.println("TC-05 Pass: report -> 2 Confirmed, 1 Cancelled, income 65 JD");
    }
}

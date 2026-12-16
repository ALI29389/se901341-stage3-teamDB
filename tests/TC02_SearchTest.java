import model.Pitch;
import org.junit.Before;
import org.junit.Test;
import service.BookingService;
import service.PitchService;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

// TC-02 (FR-2, NFR-2): browse and search pitches and free hours
public class TC02_SearchTest {

    private SampleData data;
    private PitchService pitchService;
    private BookingService bookingService;
    private LocalDate tomorrow = LocalDate.now().plusDays(1);

    @Before
    public void setUp() {
        data = new SampleData();
        pitchService = new PitchService(data.pitches, data.slots, data.bookings);
        bookingService = new BookingService(data.bookings, data.pitches, data.slots);
    }

    @Test
    public void searchAllShowsOnlyOpenPitches() throws Exception {
        List<Pitch> result = pitchService.searchPitches("All");
        // Pitch 4 is under maintenance so it is not shown
        assertEquals(3, result.size());
        System.out.println("TC-02 Pass: search All -> " + result.size() + " open pitches (Pitch 4 is hidden, Maintenance)");
    }

    @Test
    public void searchByTypeIndoor() throws Exception {
        List<Pitch> result = pitchService.searchPitches("Indoor");
        assertEquals(1, result.size());
        assertEquals("Pitch 3", result.get(0).getPitchName());
        System.out.println("TC-02 Pass: search Indoor -> " + result.get(0).getPitchName());
    }

    @Test
    public void bookedHourIsShownAsBooked() throws Exception {
        bookingService.bookPitch(data.ali, 2, 4, tomorrow); // Pitch 2 at 7 PM
        Set<String> booked = pitchService.getBookedHours(tomorrow);
        assertTrue(booked.contains("2-4"));
        assertFalse(booked.contains("1-4"));
        System.out.println("TC-02 Pass: Pitch 2 at 7 PM is gray (booked), Pitch 1 at 7 PM is still free");
    }

    @Test
    public void searchingADayInThePastIsRejected() {
        try {
            pitchService.readDate(LocalDate.now().minusDays(1).toString());
            fail("past day should be rejected");
        } catch (IllegalArgumentException e) {
            System.out.println("TC-02 Pass: past day -> \"" + e.getMessage() + "\"");
        }
    }
}

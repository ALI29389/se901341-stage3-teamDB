package service;

import dao.BookingDAO;
import dao.PitchDAO;
import dao.TimeSlotDAO;
import model.Booking;
import model.Pitch;
import model.TimeSlot;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Tier 2: FR-2 browse and search pitches and free hours
public class PitchService {

    private PitchDAO pitchDAO;
    private TimeSlotDAO timeSlotDAO;
    private BookingDAO bookingDAO;

    public PitchService(PitchDAO pitchDAO, TimeSlotDAO timeSlotDAO, BookingDAO bookingDAO) {
        this.pitchDAO = pitchDAO;
        this.timeSlotDAO = timeSlotDAO;
        this.bookingDAO = bookingDAO;
    }

    // type is "All", "Indoor" or "Outdoor". We only show pitches that are open (not Maintenance)
    public List<Pitch> searchPitches(String type) throws SQLException {
        List<Pitch> list;
        if (type == null || type.isEmpty() || type.equals("All")) {
            list = pitchDAO.getAll();
        } else if (type.equals("Indoor") || type.equals("Outdoor")) {
            list = pitchDAO.getByType(type);
        } else {
            throw new IllegalArgumentException("Please choose a correct pitch type");
        }

        List<Pitch> result = new ArrayList<>();
        for (Pitch p : list) {
            if (p.isAvailable()) {
                result.add(p);
            }
        }
        return result;
    }

    public List<TimeSlot> getTimeSlots() throws SQLException {
        return timeSlotDAO.getAll();
    }

    // the booked hours of one day as "pitchId-slotId" (one query only, NFR-2)
    public Set<String> getBookedHours(LocalDate date) throws SQLException {
        Set<String> booked = new HashSet<>();
        for (Booking b : bookingDAO.getConfirmedByDate(date)) {
            booked.add(b.getPitchId() + "-" + b.getSlotId());
        }
        return booked;
    }

    // hours that already passed (only today has them)
    public Set<Integer> getPastSlots(LocalDate date, List<TimeSlot> slots) {
        Set<Integer> past = new HashSet<>();
        for (TimeSlot s : slots) {
            if (BookingService.isPast(date, s)) {
                past.add(s.getSlotId());
            }
        }
        return past;
    }

    // reads the date from the search form (empty = today). NFR-5: no days in the past
    public LocalDate readDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return LocalDate.now();
        }
        LocalDate date;
        try {
            date = LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Please choose a correct date");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("You can't search a day in the past");
        }
        return date;
    }

    public Pitch getPitch(int pitchId) throws SQLException {
        return pitchDAO.getById(pitchId);
    }

    public TimeSlot getTimeSlot(int slotId) throws SQLException {
        return timeSlotDAO.getById(slotId);
    }
}

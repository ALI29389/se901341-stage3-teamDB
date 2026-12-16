import dao.BookingDAO;
import model.Booking;
import model.Pitch;
import model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// fake Bookings table in memory
public class FakeBookingDAO extends BookingDAO {

    private List<Booking> bookings = new ArrayList<>();
    private int nextId = 1;

    private FakeUserDAO users;
    private FakePitchDAO pitches;
    private FakeTimeSlotDAO slots;

    public FakeBookingDAO(FakeUserDAO users, FakePitchDAO pitches, FakeTimeSlotDAO slots) {
        this.users = users;
        this.pitches = pitches;
        this.slots = slots;
    }

    @Override
    public int add(Booking booking) {
        booking.setBookingId(nextId);
        bookings.add(booking);
        nextId++;
        return booking.getBookingId();
    }

    @Override
    public Booking getById(int bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId() == bookingId) {
                return b;
            }
        }
        return null;
    }

    @Override
    public List<Booking> getByUser(int userId) {
        List<Booking> list = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUserId() == userId) {
                list.add(withExtraInfo(b));
            }
        }
        return list;
    }

    @Override
    public List<Booking> getByDate(LocalDate date) {
        List<Booking> list = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getBookingDate().equals(date)) {
                list.add(withExtraInfo(b));
            }
        }
        return list;
    }

    @Override
    public List<Booking> getConfirmedByDate(LocalDate date) {
        List<Booking> list = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getBookingDate().equals(date) && b.isConfirmed()) {
                list.add(b);
            }
        }
        return list;
    }

    @Override
    public boolean isTaken(int pitchId, int slotId, LocalDate date, int ignoreBookingId) {
        for (Booking b : bookings) {
            if (b.getPitchId() == pitchId && b.getSlotId() == slotId && b.getBookingDate().equals(date)
                    && b.isConfirmed() && b.getBookingId() != ignoreBookingId) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void updateDateAndSlot(int bookingId, LocalDate newDate, int newSlotId) {
        Booking b = getById(bookingId);
        b.setBookingDate(newDate);
        b.setSlotId(newSlotId);
    }

    @Override
    public void updateStatus(int bookingId, String status) {
        getById(bookingId).setStatus(status);
    }

    @Override
    public int countByPitch(int pitchId) {
        int count = 0;
        for (Booking b : bookings) {
            if (b.getPitchId() == pitchId) {
                count++;
            }
        }
        return count;
    }

    // like the JOIN in the real BookingDAO
    private Booking withExtraInfo(Booking b) {
        User user = users.findById(b.getUserId());
        Pitch pitch = pitches.getById(b.getPitchId());
        b.setPlayerName(user.getFullName());
        b.setPitchName(pitch.getPitchName());
        b.setPrice(pitch.getPricePerHour());
        b.setTimeLabel(slots.getById(b.getSlotId()).getLabel());
        return b;
    }
}

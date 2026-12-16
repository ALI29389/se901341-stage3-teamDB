package service;

import dao.BookingDAO;
import dao.PitchDAO;
import dao.TimeSlotDAO;
import model.Booking;
import model.Pitch;
import model.TimeSlot;
import model.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Tier 2: FR-3 book a pitch, FR-4 modify or cancel a booking
public class BookingService {

    // the check and the save happen together, so two players can't take the same hour (NFR-4)
    private static final Object LOCK = new Object();

    private BookingDAO bookingDAO;
    private PitchDAO pitchDAO;
    private TimeSlotDAO timeSlotDAO;

    public BookingService(BookingDAO bookingDAO, PitchDAO pitchDAO, TimeSlotDAO timeSlotDAO) {
        this.bookingDAO = bookingDAO;
        this.pitchDAO = pitchDAO;
        this.timeSlotDAO = timeSlotDAO;
    }

    // FR-3: book one hour. Returns the booking number
    public int bookPitch(User user, int pitchId, int slotId, LocalDate date) throws SQLException {
        if (user == null || !"Player".equals(user.getRole())) {
            throw new SecurityException("Only players can book a pitch");
        }
        if (date == null) {
            throw new IllegalArgumentException("Please choose a correct date");
        }

        Pitch pitch = pitchDAO.getById(pitchId);
        if (pitch == null) {
            throw new IllegalArgumentException("Pitch not found");
        }
        if (!pitch.isAvailable()) {
            throw new IllegalArgumentException("This pitch is under maintenance");
        }

        TimeSlot slot = timeSlotDAO.getById(slotId);
        if (slot == null) {
            throw new IllegalArgumentException("Please choose a correct hour");
        }
        if (isPast(date, slot)) {
            throw new IllegalArgumentException("You can't book a time in the past");
        }

        synchronized (LOCK) {
            if (bookingDAO.isTaken(pitchId, slotId, date, 0)) {
                throw new IllegalArgumentException("Sorry, this hour is already booked");
            }
            Booking booking = new Booking(0, user.getUserId(), pitchId, slotId, date, "Confirmed");
            return bookingDAO.add(booking);
        }
    }

    public List<Booking> getMyBookings(User user) throws SQLException {
        return bookingDAO.getByUser(user.getUserId());
    }

    // gets one booking with the pitch name and the hour (for the Modify page)
    public Booking getBookingDetails(User user, int bookingId) throws SQLException {
        Booking booking = findBooking(bookingId);
        checkOwner(user, booking);

        Pitch pitch = pitchDAO.getById(booking.getPitchId());
        TimeSlot slot = timeSlotDAO.getById(booking.getSlotId());
        booking.setPitchName(pitch.getPitchName());
        booking.setPrice(pitch.getPricePerHour());
        booking.setTimeLabel(slot.getLabel());
        return booking;
    }

    // FR-4: change the day or the hour of a booking
    public void modifyBooking(User user, int bookingId, LocalDate newDate, int newSlotId) throws SQLException {
        Booking booking = findBooking(bookingId);
        if (user == null || booking.getUserId() != user.getUserId()) {
            throw new SecurityException("You can only modify your own bookings");
        }
        if (!booking.isConfirmed()) {
            throw new IllegalArgumentException("This booking is cancelled, you can't modify it");
        }
        TimeSlot oldSlot = timeSlotDAO.getById(booking.getSlotId());
        if (isPast(booking.getBookingDate(), oldSlot)) {
            throw new IllegalArgumentException("You can't modify a booking after its time");
        }

        if (newDate == null) {
            throw new IllegalArgumentException("Please choose a correct date");
        }
        TimeSlot newSlot = timeSlotDAO.getById(newSlotId);
        if (newSlot == null) {
            throw new IllegalArgumentException("Please choose a correct hour");
        }
        if (isPast(newDate, newSlot)) {
            throw new IllegalArgumentException("You can't move the booking to a time in the past");
        }

        synchronized (LOCK) {
            if (bookingDAO.isTaken(booking.getPitchId(), newSlotId, newDate, bookingId)) {
                throw new IllegalArgumentException("Sorry, this hour is already booked");
            }
            bookingDAO.updateDateAndSlot(bookingId, newDate, newSlotId);
        }
    }

    // FR-4: the player cancels his booking (the admin can cancel any booking)
    public void cancelBooking(User user, int bookingId) throws SQLException {
        Booking booking = findBooking(bookingId);
        checkOwner(user, booking);
        if (!booking.isConfirmed()) {
            throw new IllegalArgumentException("This booking is already cancelled");
        }
        TimeSlot slot = timeSlotDAO.getById(booking.getSlotId());
        if (isPast(booking.getBookingDate(), slot)) {
            throw new IllegalArgumentException("You can't cancel a booking after its time");
        }
        // we don't delete the booking, we only change its status (booking history)
        bookingDAO.updateStatus(bookingId, "Cancelled");
    }

    // true if the start of this hour already passed
    public static boolean isPast(LocalDate date, TimeSlot slot) {
        LocalDateTime start = LocalDateTime.of(date, slot.getStartTime());
        return start.isBefore(LocalDateTime.now());
    }

    private Booking findBooking(int bookingId) throws SQLException {
        Booking booking = bookingDAO.getById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found");
        }
        return booking;
    }

    // a player can only touch his own bookings, the admin can touch all of them (NFR-3)
    private void checkOwner(User user, Booking booking) {
        if (user == null) {
            throw new SecurityException("Please login first");
        }
        if (!user.isAdmin() && booking.getUserId() != user.getUserId()) {
            throw new SecurityException("You can only change your own bookings");
        }
    }
}

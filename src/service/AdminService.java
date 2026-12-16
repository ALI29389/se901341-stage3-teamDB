package service;

import dao.BookingDAO;
import dao.PitchDAO;
import model.Booking;
import model.Pitch;
import model.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Tier 2: FR-5 the admin manages the pitches and sees the reports
public class AdminService {

    private PitchDAO pitchDAO;
    private BookingDAO bookingDAO;

    public AdminService(PitchDAO pitchDAO, BookingDAO bookingDAO) {
        this.pitchDAO = pitchDAO;
        this.bookingDAO = bookingDAO;
    }

    public List<Pitch> getAllPitches(User admin) throws SQLException {
        checkAdmin(admin);
        return pitchDAO.getAll();
    }

    public Pitch getPitch(User admin, int pitchId) throws SQLException {
        checkAdmin(admin);
        Pitch pitch = pitchDAO.getById(pitchId);
        if (pitch == null) {
            throw new IllegalArgumentException("Pitch not found");
        }
        return pitch;
    }

    // returns the new pitch_id
    public int addPitch(User admin, String name, String type, String priceText, String status) throws SQLException {
        checkAdmin(admin);
        Pitch pitch = makePitch(0, name, type, priceText, status);
        checkNameNotUsed(pitch.getPitchName(), 0);
        return pitchDAO.add(pitch);
    }

    public void updatePitch(User admin, int pitchId, String name, String type, String priceText, String status)
            throws SQLException {
        checkAdmin(admin);
        if (pitchDAO.getById(pitchId) == null) {
            throw new IllegalArgumentException("Pitch not found");
        }
        Pitch pitch = makePitch(pitchId, name, type, priceText, status);
        checkNameNotUsed(pitch.getPitchName(), pitchId);
        pitchDAO.update(pitch);
    }

    public void deletePitch(User admin, int pitchId) throws SQLException {
        checkAdmin(admin);
        if (pitchDAO.getById(pitchId) == null) {
            throw new IllegalArgumentException("Pitch not found");
        }
        // NFR-4: no bookings without a pitch
        if (bookingDAO.countByPitch(pitchId) > 0) {
            throw new IllegalArgumentException("This pitch has bookings, so it can't be deleted. You can set it to Maintenance instead");
        }
        pitchDAO.delete(pitchId);
    }

    // all the bookings of one day (confirmed and cancelled)
    public List<Booking> getReport(User admin, LocalDate date) throws SQLException {
        checkAdmin(admin);
        if (date == null) {
            date = LocalDate.now();
        }
        return bookingDAO.getByDate(date);
    }

    public static int countStatus(List<Booking> bookings, String status) {
        int count = 0;
        for (Booking b : bookings) {
            if (status.equals(b.getStatus())) {
                count++;
            }
        }
        return count;
    }

    // money from the confirmed bookings only
    public static double totalIncome(List<Booking> bookings) {
        double total = 0;
        for (Booking b : bookings) {
            if (b.isConfirmed()) {
                total += b.getPrice();
            }
        }
        return total;
    }

    // NFR-3: we check the role here too, not only in the page
    private void checkAdmin(User user) {
        if (user == null || !user.isAdmin()) {
            throw new SecurityException("Access denied: this page is for the Admin only");
        }
    }

    // NFR-5: check the data before saving
    private Pitch makePitch(int pitchId, String name, String type, String priceText, String status) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter the pitch name");
        }
        name = name.trim();
        if (name.length() > 50) {
            throw new IllegalArgumentException("The pitch name is too long (max 50 letters)");
        }
        if (!"Indoor".equals(type) && !"Outdoor".equals(type)) {
            throw new IllegalArgumentException("Please choose the pitch type");
        }
        if (!"Available".equals(status) && !"Maintenance".equals(status)) {
            throw new IllegalArgumentException("Please choose the pitch status");
        }

        double price;
        try {
            price = Double.parseDouble(priceText.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Please enter a correct price");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("The price must be more than 0");
        }
        if (price > 1000) {
            throw new IllegalArgumentException("The price is too high");
        }
        return new Pitch(pitchId, name, type, price, status);
    }

    private void checkNameNotUsed(String name, int ignorePitchId) throws SQLException {
        for (Pitch p : pitchDAO.getAll()) {
            if (p.getPitchName().equalsIgnoreCase(name) && p.getPitchId() != ignorePitchId) {
                throw new IllegalArgumentException("There is already a pitch with this name");
            }
        }
    }
}

package dao;

import db.DBConnection;
import model.Booking;
import model.TimeSlot;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Tier 3: all the SQL for the Bookings table
public class BookingDAO {

    // returns the new booking_id
    public int add(Booking booking) throws SQLException {
        String sql = "INSERT INTO Bookings (user_id, pitch_id, slot_id, booking_date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getPitchId());
            ps.setInt(3, booking.getSlotId());
            ps.setDate(4, Date.valueOf(booking.getBookingDate()));
            ps.setString(5, booking.getStatus());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        return 0;
    }

    public Booking getById(int bookingId) throws SQLException {
        String sql = "SELECT * FROM Bookings WHERE booking_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return readBooking(rs);
            }
        }
        return null;
    }

    // My Bookings page (FR-4)
    public List<Booking> getByUser(int userId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, p.pitch_name, p.price_per_hour, t.start_time, t.end_time "
                + "FROM Bookings b "
                + "JOIN Pitches p ON b.pitch_id = p.pitch_id "
                + "JOIN Time_Slots t ON b.slot_id = t.slot_id "
                + "WHERE b.user_id = ? "
                + "ORDER BY b.booking_date DESC, t.start_time";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Booking b = readBooking(rs);
                readExtraInfo(rs, b);
                list.add(b);
            }
        }
        return list;
    }

    // Bookings report for the admin (FR-5)
    public List<Booking> getByDate(LocalDate date) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name, p.pitch_name, p.price_per_hour, t.start_time, t.end_time "
                + "FROM Bookings b "
                + "JOIN Users u ON b.user_id = u.user_id "
                + "JOIN Pitches p ON b.pitch_id = p.pitch_id "
                + "JOIN Time_Slots t ON b.slot_id = t.slot_id "
                + "WHERE b.booking_date = ? "
                + "ORDER BY t.start_time, p.pitch_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Booking b = readBooking(rs);
                readExtraInfo(rs, b);
                b.setPlayerName(rs.getString("full_name"));
                list.add(b);
            }
        }
        return list;
    }

    // only confirmed bookings of one day (to show the booked hours in gray, FR-2)
    public List<Booking> getConfirmedByDate(LocalDate date) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM Bookings WHERE booking_date = ? AND status = 'Confirmed'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readBooking(rs));
            }
        }
        return list;
    }

    // NFR-4: is there a confirmed booking for the same pitch, hour and day?
    // ignoreBookingId is used when we modify a booking (so it doesn't count itself)
    public boolean isTaken(int pitchId, int slotId, LocalDate date, int ignoreBookingId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Bookings WHERE pitch_id = ? AND slot_id = ? "
                + "AND booking_date = ? AND status = 'Confirmed' AND booking_id <> ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pitchId);
            ps.setInt(2, slotId);
            ps.setDate(3, Date.valueOf(date));
            ps.setInt(4, ignoreBookingId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    public void updateDateAndSlot(int bookingId, LocalDate newDate, int newSlotId) throws SQLException {
        String sql = "UPDATE Bookings SET booking_date = ?, slot_id = ? WHERE booking_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(newDate));
            ps.setInt(2, newSlotId);
            ps.setInt(3, bookingId);
            ps.executeUpdate();
        }
    }

    public void updateStatus(int bookingId, String status) throws SQLException {
        String sql = "UPDATE Bookings SET status = ? WHERE booking_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            ps.executeUpdate();
        }
    }

    // how many bookings a pitch has (we can't delete a pitch that has bookings)
    public int countByPitch(int pitchId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Bookings WHERE pitch_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pitchId);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    private Booking readBooking(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getInt("booking_id"),
                rs.getInt("user_id"),
                rs.getInt("pitch_id"),
                rs.getInt("slot_id"),
                rs.getDate("booking_date").toLocalDate(),
                rs.getString("status"));
    }

    private void readExtraInfo(ResultSet rs, Booking b) throws SQLException {
        b.setPitchName(rs.getString("pitch_name"));
        b.setPrice(rs.getDouble("price_per_hour"));
        TimeSlot slot = new TimeSlot(b.getSlotId(),
                rs.getTime("start_time").toLocalTime(),
                rs.getTime("end_time").toLocalTime());
        b.setTimeLabel(slot.getLabel());
    }
}

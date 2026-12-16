package model;

import java.time.LocalDate;

// One row from the Bookings table
public class Booking {

    private int bookingId;
    private int userId;
    private int pitchId;
    private int slotId;
    private LocalDate bookingDate;
    private String status; // "Confirmed" or "Cancelled"

    // extra info to show the booking on the pages (we get it with JOIN)
    private String playerName;
    private String pitchName;
    private String timeLabel;
    private double price;

    public Booking() {
    }

    public Booking(int bookingId, int userId, int pitchId, int slotId, LocalDate bookingDate, String status) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.pitchId = pitchId;
        this.slotId = slotId;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public boolean isConfirmed() {
        return "Confirmed".equals(status);
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getPitchId() {
        return pitchId;
    }

    public void setPitchId(int pitchId) {
        this.pitchId = pitchId;
    }

    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getPitchName() {
        return pitchName;
    }

    public void setPitchName(String pitchName) {
        this.pitchName = pitchName;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public void setTimeLabel(String timeLabel) {
        this.timeLabel = timeLabel;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}

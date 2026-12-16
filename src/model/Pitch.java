package model;

// One row from the Pitches table
public class Pitch {

    private int pitchId;
    private String pitchName;
    private String pitchType;     // "Indoor" or "Outdoor"
    private double pricePerHour;
    private String status;        // "Available" or "Maintenance"

    public Pitch() {
    }

    public Pitch(int pitchId, String pitchName, String pitchType, double pricePerHour, String status) {
        this.pitchId = pitchId;
        this.pitchName = pitchName;
        this.pitchType = pitchType;
        this.pricePerHour = pricePerHour;
        this.status = status;
    }

    public boolean isAvailable() {
        return "Available".equals(status);
    }

    // shows 30 instead of 30.0
    public String getPriceText() {
        if (pricePerHour == Math.floor(pricePerHour)) {
            return String.valueOf((int) pricePerHour);
        }
        return String.valueOf(pricePerHour);
    }

    public int getPitchId() {
        return pitchId;
    }

    public void setPitchId(int pitchId) {
        this.pitchId = pitchId;
    }

    public String getPitchName() {
        return pitchName;
    }

    public void setPitchName(String pitchName) {
        this.pitchName = pitchName;
    }

    public String getPitchType() {
        return pitchType;
    }

    public void setPitchType(String pitchType) {
        this.pitchType = pitchType;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

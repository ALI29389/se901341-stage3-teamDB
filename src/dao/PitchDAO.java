package dao;

import db.DBConnection;
import model.Pitch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Tier 3: all the SQL for the Pitches table
public class PitchDAO {

    public List<Pitch> getAll() throws SQLException {
        List<Pitch> list = new ArrayList<>();
        String sql = "SELECT * FROM Pitches ORDER BY pitch_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readPitch(rs));
            }
        }
        return list;
    }

    public List<Pitch> getByType(String type) throws SQLException {
        List<Pitch> list = new ArrayList<>();
        String sql = "SELECT * FROM Pitches WHERE pitch_type = ? ORDER BY pitch_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readPitch(rs));
            }
        }
        return list;
    }

    public Pitch getById(int pitchId) throws SQLException {
        String sql = "SELECT * FROM Pitches WHERE pitch_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pitchId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return readPitch(rs);
            }
        }
        return null;
    }

    // returns the new pitch_id
    public int add(Pitch pitch) throws SQLException {
        String sql = "INSERT INTO Pitches (pitch_name, pitch_type, price_per_hour, status) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pitch.getPitchName());
            ps.setString(2, pitch.getPitchType());
            ps.setDouble(3, pitch.getPricePerHour());
            ps.setString(4, pitch.getStatus());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        return 0;
    }

    public void update(Pitch pitch) throws SQLException {
        String sql = "UPDATE Pitches SET pitch_name = ?, pitch_type = ?, price_per_hour = ?, status = ? WHERE pitch_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pitch.getPitchName());
            ps.setString(2, pitch.getPitchType());
            ps.setDouble(3, pitch.getPricePerHour());
            ps.setString(4, pitch.getStatus());
            ps.setInt(5, pitch.getPitchId());
            ps.executeUpdate();
        }
    }

    public void delete(int pitchId) throws SQLException {
        String sql = "DELETE FROM Pitches WHERE pitch_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pitchId);
            ps.executeUpdate();
        }
    }

    private Pitch readPitch(ResultSet rs) throws SQLException {
        return new Pitch(
                rs.getInt("pitch_id"),
                rs.getString("pitch_name"),
                rs.getString("pitch_type"),
                rs.getDouble("price_per_hour"),
                rs.getString("status"));
    }
}

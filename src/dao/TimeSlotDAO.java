package dao;

import db.DBConnection;
import model.TimeSlot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Tier 3: all the SQL for the Time_Slots table
public class TimeSlotDAO {

    public List<TimeSlot> getAll() throws SQLException {
        List<TimeSlot> list = new ArrayList<>();
        String sql = "SELECT * FROM Time_Slots ORDER BY start_time";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readSlot(rs));
            }
        }
        return list;
    }

    public TimeSlot getById(int slotId) throws SQLException {
        String sql = "SELECT * FROM Time_Slots WHERE slot_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, slotId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return readSlot(rs);
            }
        }
        return null;
    }

    private TimeSlot readSlot(ResultSet rs) throws SQLException {
        return new TimeSlot(
                rs.getInt("slot_id"),
                rs.getTime("start_time").toLocalTime(),
                rs.getTime("end_time").toLocalTime());
    }
}

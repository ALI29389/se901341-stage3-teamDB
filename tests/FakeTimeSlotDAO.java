import dao.TimeSlotDAO;
import model.TimeSlot;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// fake Time_Slots table: 8 hours from 4 PM to 12 AM (same as schema.sql)
public class FakeTimeSlotDAO extends TimeSlotDAO {

    private List<TimeSlot> slots = new ArrayList<>();

    public FakeTimeSlotDAO() {
        for (int i = 0; i < 8; i++) {
            LocalTime start = LocalTime.of(16 + i, 0);
            slots.add(new TimeSlot(i + 1, start, start.plusHours(1)));
        }
    }

    @Override
    public List<TimeSlot> getAll() {
        return new ArrayList<>(slots);
    }

    @Override
    public TimeSlot getById(int slotId) {
        for (TimeSlot s : slots) {
            if (s.getSlotId() == slotId) {
                return s;
            }
        }
        return null;
    }
}

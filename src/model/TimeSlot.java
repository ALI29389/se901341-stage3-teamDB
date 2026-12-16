package model;

import java.time.LocalTime;

// One row from the Time_Slots table (every slot is one hour)
public class TimeSlot {

    private int slotId;
    private LocalTime startTime;
    private LocalTime endTime;

    public TimeSlot() {
    }

    public TimeSlot(int slotId, LocalTime startTime, LocalTime endTime) {
        this.slotId = slotId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // for example: "4 PM - 5 PM"
    public String getLabel() {
        return formatHour(startTime) + " - " + formatHour(endTime);
    }

    // for example: "4 PM"
    public String getStartLabel() {
        return formatHour(startTime);
    }

    // 16:00 -> "4 PM", 00:00 -> "12 AM"
    public static String formatHour(LocalTime time) {
        int hour = time.getHour();
        String amPm = (hour < 12) ? "AM" : "PM";
        int hour12 = hour % 12;
        if (hour12 == 0) {
            hour12 = 12;
        }
        return hour12 + " " + amPm;
    }

    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}

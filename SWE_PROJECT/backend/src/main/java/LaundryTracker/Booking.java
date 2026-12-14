package LaundryTracker;

import java.time.LocalDateTime;

public class Booking {

    private int bookingId;
    private int userId;
    private int machineId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;

    public Booking(int bookingId, int userId, int machineId,
                   LocalDateTime startTime, LocalDateTime endTime,
                   String status) {

        this.bookingId = bookingId;
        this.userId = userId;
        this.machineId = machineId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getBookingId() {
        return bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public int getMachineId() {
        return machineId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }
}

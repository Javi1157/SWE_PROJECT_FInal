package LaundryTracker.controller;

import LaundryTracker.service.BookingService;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import LaundryTracker.Booking;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = "http://localhost")
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/create")
    public String createBooking(@RequestBody BookingRequest request) {

        return bookingService.makeBooking(
            request.getUserId(),
            request.getMachineId(),
            request.getStartTime(),
            request.getEndTime()
        );
    }

    @GetMapping("/user/{userId}")
    public java.util.List<Booking> getUserBookings(@PathVariable int userId) {
        return bookingService.getUserBookings(userId);
    }

    @PutMapping("/cancel/{bookingId}/{userId}")
    public String cancelBooking(@PathVariable int bookingId, @PathVariable int userId) {

        bookingService.cancelBooking(bookingId, userId);

        return "Booking cancelled";
    }

    @PutMapping("/update/{bookingId}")
    public String updateBooking(
            @PathVariable int bookingId,
            @RequestBody BookingRequest request) {

        return bookingService.updateBooking(
            bookingId,
            request.getUserId(),
            request.getMachineId(),
            request.getStartTime(),
            request.getEndTime()
        );
    }

    public static class BookingRequest {

        private int userId;
        private int machineId;
        private LocalDateTime startTime;
        private LocalDateTime endTime;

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

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public void setMachineId(int machineId) {
            this.machineId = machineId;
        }

        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public void setEndTime(LocalDateTime endTime) {
            this.endTime = endTime;
        }
    }
}

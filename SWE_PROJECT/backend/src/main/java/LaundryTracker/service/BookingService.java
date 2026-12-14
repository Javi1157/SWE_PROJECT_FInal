package LaundryTracker.service;

import LaundryTracker.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import LaundryTracker.Booking;

@Service
public class BookingService {

    private BookingRepository bookingRepository;
    private NotificationService notificationService;

    public BookingService(BookingRepository bookingRepository,
                          NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
    }

    public String makeBooking(int userId, int machineId,
                              LocalDateTime startTime, LocalDateTime endTime) {

        if (!bookingRepository.machineExists(machineId)) {
            return "Machine does not exist";
        }

        if (!endTime.isAfter(startTime)) {
            return "End time must be after start time";
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            return "You cannot book a time in the past";
        }

        if (startTime.isAfter(LocalDateTime.now().plusHours(24))) {
            return "Bookings can only be made 24 hours in advance";
        }

        long minutes = Duration.between(startTime, endTime).toMinutes();

        if (minutes > 90) {
            return "Bookings cannot be longer than 90 minutes";
        }

        if (bookingRepository.isMachineUnderMaintenance(machineId)) {
            return "Machine is under maintenance";
        }

        if (bookingRepository.countActiveBookings(userId) >= 2) {
            return "You already have two active bookings";
        }

        if (bookingRepository.isMachineBooked(machineId, startTime, endTime)) {
            return "Machine is already booked during that time";
        }

        bookingRepository.addBooking(userId, machineId, startTime, endTime);

        return "Booking successful";
    }

    public List<Booking> getUserBookings(int userId) {
        return bookingRepository.getUserBookings(userId);
    }

    public void cancelBooking(int bookingId, int userId) {
        bookingRepository.cancelBooking(bookingId, userId);
    }

    public String updateBooking(int bookingId, int userId, int machineId,
                                LocalDateTime startTime, LocalDateTime endTime) {

        if (!bookingRepository.bookingExists(bookingId, userId)) {
            return "Booking does not exist";
        }

        if (!bookingRepository.machineExists(machineId)) {
            return "Machine does not exist";
        }

        if (!endTime.isAfter(startTime)) {
            return "End time must be after start time";
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            return "You cannot book a time in the past";
        }

        if (startTime.isAfter(LocalDateTime.now().plusHours(24))) {
            return "Bookings can only be made 24 hours in advance";
        }

        long minutes = Duration.between(startTime, endTime).toMinutes();

        if (minutes > 90) {
            return "Bookings cannot be longer than 90 minutes";
        }

        if (bookingRepository.isMachineUnderMaintenance(machineId)) {
            return "Machine is under maintenance";
        }

        if (bookingRepository.isMachineBookedForUpdate(
                machineId, startTime, endTime, bookingId)) {
            return "Machine is already booked during that time";
        }

        bookingRepository.updateBooking(
            bookingId, userId, machineId, startTime, endTime
        );

        return "Booking updated successfully";
    }

    @Scheduled(fixedRate = 60000)
    public void checkFinishedBookings() {

        List<Map<String, Object>> finishedBookings =
                bookingRepository.getFinishedBookings();

        for (Map<String, Object> booking : finishedBookings) {

            int bookingId =
                    ((Number) booking.get("booking_id")).intValue();

            int userId =
                    ((Number) booking.get("user_id")).intValue();

            if (bookingRepository.completeBooking(bookingId) > 0) {

                for (int attempt = 1; attempt <= 3; attempt++) {
                    try {
                        notificationService.sendNotification(userId, bookingId);
                        break;
                    } catch (Exception e) {
                        System.err.println(
                            "Notification attempt " + attempt +
                            " failed for booking " + bookingId
                        );
                    }
                }
            }
        }

        notificationService.retryMissingNotifications();
    }
}
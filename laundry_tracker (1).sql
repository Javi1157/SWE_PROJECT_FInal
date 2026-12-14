-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 13, 2026 at 04:09 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `laundry_tracker`
--

-- --------------------------------------------------------

--
-- Table structure for table `bookings`
--

CREATE TABLE `bookings` (
  `booking_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `machine_id` int(11) NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` enum('active','completed','cancelled') NOT NULL DEFAULT 'active'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bookings`
--

INSERT INTO `bookings` (`booking_id`, `user_id`, `machine_id`, `start_time`, `end_time`, `status`) VALUES
(2, 2, 1, '2026-11-19 17:00:00', '2026-11-19 17:30:00', 'cancelled'),
(3, 2, 1, '2026-12-07 17:20:00', '2026-12-07 18:05:00', 'completed'),
(4, 2, 1, '2026-12-06 20:32:00', '2026-12-06 21:17:00', 'cancelled'),
(5, 2, 1, '2026-12-10 21:10:00', '2026-12-10 21:10:01', 'completed'),
(6, 2, 1, '2026-12-10 21:32:00', '2026-12-10 21:30:28', 'completed'),
(7, 2, 1, '2026-12-10 21:35:00', '2026-12-10 21:34:34', 'completed'),
(8, 2, 1, '2026-12-10 22:15:00', '2026-12-10 22:45:00', 'completed'),
(9, 3, 2, '2026-12-10 22:17:00', '2026-12-10 22:47:00', 'completed'),
(10, 2, 6, '2026-12-10 22:23:00', '2026-12-10 23:08:00', 'cancelled'),
(11, 2, 13, '2026-12-10 22:51:00', '2026-12-10 22:50:24', 'completed'),
(12, 2, 8, '2026-12-10 22:58:00', '2026-12-10 23:28:00', 'cancelled'),
(13, 2, 21, '2026-12-10 22:59:00', '2026-12-10 23:29:00', 'cancelled'),
(14, 2, 1, '2026-12-10 23:03:00', '2026-12-10 23:48:00', 'completed'),
(15, 2, 1, '2026-12-12 20:58:00', '2026-12-12 21:43:00', 'active'),
(16, 2, 4, '2026-12-12 21:58:00', '2026-12-12 22:28:00', 'active');

-- --------------------------------------------------------

--
-- Table structure for table `machines`
--

CREATE TABLE `machines` (
  `machine_id` int(11) NOT NULL,
  `machine_type` enum('washer','dryer') NOT NULL,
  `status` enum('available','booked','maintenance') NOT NULL DEFAULT 'available'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `machines`
--

INSERT INTO `machines` (`machine_id`, `machine_type`, `status`) VALUES
(1, 'washer', 'available'),
(2, 'washer', 'available'),
(3, 'washer', 'booked'),
(4, 'dryer', 'available'),
(5, 'dryer', 'available'),
(6, 'dryer', 'available'),
(7, 'washer', 'available'),
(8, 'washer', 'available'),
(9, 'washer', 'available'),
(10, 'washer', 'available'),
(11, 'washer', 'available'),
(12, 'washer', 'available'),
(13, 'washer', 'available'),
(14, 'washer', 'available'),
(15, 'washer', 'available'),
(16, 'dryer', 'available'),
(17, 'dryer', 'available'),
(18, 'dryer', 'available'),
(19, 'dryer', 'available'),
(20, 'dryer', 'available'),
(21, 'dryer', 'available'),
(22, 'dryer', 'available'),
(23, 'dryer', 'available'),
(24, 'dryer', 'available');

-- --------------------------------------------------------

--
-- Table structure for table `notifications`
--

CREATE TABLE `notifications` (
  `notification_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `booking_id` int(11) DEFAULT NULL,
  `message` text NOT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `notifications`
--

INSERT INTO `notifications` (`notification_id`, `user_id`, `booking_id`, `message`, `is_read`, `created_at`) VALUES
(2, 2, 3, 'Your laundry booking has finished.', 1, '2026-12-10 21:06:07'),
(3, 2, 5, 'Your laundry booking has finished.', 1, '2026-12-10 21:11:07'),
(4, 2, 6, 'Your laundry booking has finished.', 1, '2026-12-10 21:32:32'),
(5, 2, 7, 'Your laundry booking has finished.', 1, '2026-12-10 21:36:32'),
(6, 2, 8, 'Your laundry booking has finished.', 1, '2026-12-10 22:45:08'),
(7, 3, 9, 'Your laundry booking has finished.', 0, '2026-12-10 22:47:08'),
(8, 2, 11, 'Your laundry booking has finished.', 1, '2026-12-10 22:52:08'),
(9, 2, 14, 'Your laundry booking has finished.', 1, '2026-12-12 20:55:52');

-- --------------------------------------------------------

--
-- Table structure for table `reports`
--

CREATE TABLE `reports` (
  `report_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `machine_id` int(11) NOT NULL,
  `issue_type` varchar(100) NOT NULL,
  `details` text DEFAULT NULL,
  `status` varchar(20) DEFAULT 'pending',
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `reports`
--

INSERT INTO `reports` (`report_id`, `user_id`, `machine_id`, `issue_type`, `details`, `status`, `created_at`) VALUES
(2, 2, 1, 'Leaking', 'It\'s leaking!!!', 'resolved', '2026-12-06 20:18:06'),
(3, 3, 6, 'Won\'t start', 'This thing not starting cuh', 'resolved', '2026-12-10 22:18:45');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password_hash` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `name`, `email`, `password_hash`) VALUES
(2, 'Bruce Banner', 'bruce.banner@gmail.com', '$2a$10$8fKpcLdNevHWWvD5AmRRLO45lw4LoUbMbWJ0oDHQu9LiBMOwREFIG'),
(3, 'Tony Stark', 'tony.stark@gmail.com', '$2a$10$AczOaL0FgGusrFfyKdx6p.Qbzu28rIds02HNb.aMrOTN7BkM/9Gli');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bookings`
--
ALTER TABLE `bookings`
  ADD PRIMARY KEY (`booking_id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `machine_id` (`machine_id`);

--
-- Indexes for table `machines`
--
ALTER TABLE `machines`
  ADD PRIMARY KEY (`machine_id`);

--
-- Indexes for table `notifications`
--
ALTER TABLE `notifications`
  ADD PRIMARY KEY (`notification_id`),
  ADD KEY `fk_notifications_users` (`user_id`),
  ADD KEY `fk_notifications_bookings` (`booking_id`);

--
-- Indexes for table `reports`
--
ALTER TABLE `reports`
  ADD PRIMARY KEY (`report_id`),
  ADD KEY `fk_reports_users` (`user_id`),
  ADD KEY `fk_reports_machines` (`machine_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bookings`
--
ALTER TABLE `bookings`
  MODIFY `booking_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT for table `machines`
--
ALTER TABLE `machines`
  MODIFY `machine_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=25;

--
-- AUTO_INCREMENT for table `notifications`
--
ALTER TABLE `notifications`
  MODIFY `notification_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `reports`
--
ALTER TABLE `reports`
  MODIFY `report_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `bookings`
--
ALTER TABLE `bookings`
  ADD CONSTRAINT `bookings_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `bookings_ibfk_2` FOREIGN KEY (`machine_id`) REFERENCES `machines` (`machine_id`);

--
-- Constraints for table `notifications`
--
ALTER TABLE `notifications`
  ADD CONSTRAINT `fk_notifications_bookings` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`booking_id`),
  ADD CONSTRAINT `fk_notifications_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `reports`
--
ALTER TABLE `reports`
  ADD CONSTRAINT `fk_reports_machines` FOREIGN KEY (`machine_id`) REFERENCES `machines` (`machine_id`),
  ADD CONSTRAINT `fk_reports_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

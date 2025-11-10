-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: May 23, 2025 at 09:24 PM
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
-- Database: `library_db`
--

DELIMITER $$
--
-- Procedures
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `update_book_availability` ()   BEGIN
    UPDATE books b
    SET b.available = (b.quantity > 0 AND b.quantity > (
        SELECT COUNT(*) FROM loans l 
        WHERE l.book_id = b.id AND l.returned = FALSE
    ));
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `books`
--

CREATE TABLE `books` (
  `id` int(11) NOT NULL,
  `title` varchar(200) NOT NULL,
  `author` varchar(100) NOT NULL,
  `isbn` varchar(20) NOT NULL,
  `quantity` int(11) NOT NULL DEFAULT 0,
  `category` varchar(50) NOT NULL,
  `available` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `books`
--

INSERT INTO `books` (`id`, `title`, `author`, `isbn`, `quantity`, `category`, `available`, `created_at`, `updated_at`) VALUES
(1, 'To Kill a Mockingbird', 'Harper Lee', '9780061120084', 5, 'Fiction', 1, '2025-05-23 07:56:29', '2025-05-23 14:01:17'),
(2, '1984', 'George Orwell', '9780451524935', 5, 'Science Fiction', 1, '2025-05-23 07:56:29', '2025-05-23 18:22:03'),
(3, 'The Great Gatsby', 'F. Scott Fitzgerald', '9780743273565', 2, 'Fiction', 1, '2025-05-23 07:56:29', '2025-05-23 19:21:59'),
(4, 'Pride and Prejudice', 'Jane Austen', '9780141439518', 3, 'Classic', 1, '2025-05-23 07:56:29', '2025-05-23 17:17:56'),
(5, 'The Hobbit', 'J.R.R. Tolkien', '9780547928227', 5, 'Fantasy', 1, '2025-05-23 07:56:29', '2025-05-23 19:23:21');

-- --------------------------------------------------------

--
-- Table structure for table `book_authors`
--

CREATE TABLE `book_authors` (
  `book_id` int(11) NOT NULL,
  `author_name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `categories`
--

CREATE TABLE `categories` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `description` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `fines`
--

CREATE TABLE `fines` (
  `id` int(11) NOT NULL,
  `loan_id` int(11) NOT NULL,
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `paid` tinyint(1) NOT NULL DEFAULT 0,
  `payment_date` date DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loans`
--

CREATE TABLE `loans` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `book_id` int(11) NOT NULL,
  `issue_date` date NOT NULL,
  `due_date` date NOT NULL,
  `return_date` date DEFAULT NULL,
  `returned` tinyint(1) NOT NULL DEFAULT 0,
  `fine` decimal(10,2) DEFAULT 0.00,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loans`
--

INSERT INTO `loans` (`id`, `user_id`, `book_id`, `issue_date`, `due_date`, `return_date`, `returned`, `fine`, `created_at`, `updated_at`) VALUES
(1, 2, 1, '2025-05-23', '2025-06-06', '2025-05-23', 1, 0.00, '2025-05-23 13:59:28', '2025-05-23 14:01:17'),
(2, 2, 2, '2025-05-24', '2025-06-07', NULL, 0, 0.00, '2025-05-23 17:09:36', '2025-05-23 17:09:36'),
(3, 2, 2, '2025-05-24', '2025-06-07', NULL, 0, 0.00, '2025-05-23 17:09:41', '2025-05-23 17:09:41'),
(4, 2, 2, '2025-05-24', '2025-06-07', NULL, 0, 0.00, '2025-05-23 17:09:45', '2025-05-23 17:09:45'),
(5, 2, 2, '2025-05-24', '2025-06-07', NULL, 0, 0.00, '2025-05-23 17:09:49', '2025-05-23 17:09:49'),
(6, 2, 4, '2025-05-24', '2025-06-07', NULL, 0, 0.00, '2025-05-23 17:17:56', '2025-05-23 17:17:56'),
(7, 2, 3, '2025-05-24', '2025-06-07', NULL, 0, 0.00, '2025-05-23 18:20:32', '2025-05-23 18:20:32'),
(8, 2, 5, '2025-05-24', '2025-06-07', '2025-05-24', 1, 0.00, '2025-05-23 19:21:59', '2025-05-23 19:23:21');

--
-- Triggers `loans`
--
DELIMITER $$
CREATE TRIGGER `after_loan_insert` AFTER INSERT ON `loans` FOR EACH ROW BEGIN
    CALL update_book_availability();
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `after_loan_update` AFTER UPDATE ON `loans` FOR EACH ROW BEGIN
    CALL update_book_availability();
END
$$
DELIMITER ;
DELIMITER $$
CREATE TRIGGER `calculate_fine_on_return` BEFORE UPDATE ON `loans` FOR EACH ROW BEGIN
    IF NEW.returned = TRUE AND OLD.returned = FALSE THEN
        IF NEW.return_date > OLD.due_date THEN
            SET NEW.fine = DATEDIFF(NEW.return_date, OLD.due_date) * 0.50;
        END IF;
    END IF;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Stand-in structure for view `overdue_books_view`
-- (See below for the actual view)
--
CREATE TABLE `overdue_books_view` (
`loan_id` int(11)
,`book_title` varchar(200)
,`isbn` varchar(20)
,`borrower_name` varchar(100)
,`borrower_email` varchar(100)
,`issue_date` date
,`due_date` date
,`days_overdue` int(7)
,`fine_amount` decimal(9,2)
);

-- --------------------------------------------------------

--
-- Table structure for table `reservations`
--

CREATE TABLE `reservations` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `book_id` int(11) NOT NULL,
  `reservation_date` date NOT NULL,
  `status` enum('pending','fulfilled','cancelled') NOT NULL DEFAULT 'pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `role` enum('admin','user') NOT NULL DEFAULT 'user',
  `name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `role`, `name`, `email`, `created_at`, `updated_at`) VALUES
(1, 'admin', 'admin123', 'admin', 'Administrator', 'admin@library.com', '2025-05-23 07:56:29', '2025-05-23 07:56:29'),
(2, 'user1', 'user123', 'user', 'John Doe', 'john@example.com', '2025-05-23 07:56:29', '2025-05-23 07:56:29');

-- --------------------------------------------------------

--
-- Structure for view `overdue_books_view`
--
DROP TABLE IF EXISTS `overdue_books_view`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `overdue_books_view`  AS SELECT `l`.`id` AS `loan_id`, `b`.`title` AS `book_title`, `b`.`isbn` AS `isbn`, `u`.`name` AS `borrower_name`, `u`.`email` AS `borrower_email`, `l`.`issue_date` AS `issue_date`, `l`.`due_date` AS `due_date`, to_days(curdate()) - to_days(`l`.`due_date`) AS `days_overdue`, (to_days(curdate()) - to_days(`l`.`due_date`)) * 0.50 AS `fine_amount` FROM ((`loans` `l` join `books` `b` on(`l`.`book_id` = `b`.`id`)) join `users` `u` on(`l`.`user_id` = `u`.`id`)) WHERE `l`.`returned` = 0 AND `l`.`due_date` < curdate() ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `books`
--
ALTER TABLE `books`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `isbn` (`isbn`),
  ADD KEY `idx_books_title` (`title`),
  ADD KEY `idx_books_author` (`author`),
  ADD KEY `idx_books_category` (`category`);

--
-- Indexes for table `book_authors`
--
ALTER TABLE `book_authors`
  ADD PRIMARY KEY (`book_id`,`author_name`);

--
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `fines`
--
ALTER TABLE `fines`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`);

--
-- Indexes for table `loans`
--
ALTER TABLE `loans`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_loans_user_id` (`user_id`),
  ADD KEY `idx_loans_book_id` (`book_id`),
  ADD KEY `idx_loans_due_date` (`due_date`),
  ADD KEY `idx_loans_returned` (`returned`);

--
-- Indexes for table `reservations`
--
ALTER TABLE `reservations`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `book_id` (`book_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `idx_users_username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `books`
--
ALTER TABLE `books`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `categories`
--
ALTER TABLE `categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `fines`
--
ALTER TABLE `fines`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loans`
--
ALTER TABLE `loans`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `reservations`
--
ALTER TABLE `reservations`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `book_authors`
--
ALTER TABLE `book_authors`
  ADD CONSTRAINT `book_authors_ibfk_1` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `fines`
--
ALTER TABLE `fines`
  ADD CONSTRAINT `fines_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `loans`
--
ALTER TABLE `loans`
  ADD CONSTRAINT `loans_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `loans_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `reservations`
--
ALTER TABLE `reservations`
  ADD CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`book_id`) REFERENCES `books` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

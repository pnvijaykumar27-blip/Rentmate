-- RentMate AI Seed Data
USE `rentmate_db`;

-- Clear existing data in reverse dependency order
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `audit_logs`;
TRUNCATE TABLE `notifications`;
TRUNCATE TABLE `messages`;
TRUNCATE TABLE `conversations`;
TRUNCATE TABLE `maintenance_updates`;
TRUNCATE TABLE `maintenance_requests`;
TRUNCATE TABLE `rent_receipts`;
TRUNCATE TABLE `payments`;
TRUNCATE TABLE `leases`;
TRUNCATE TABLE `property_images`;
TRUNCATE TABLE `properties`;
TRUNCATE TABLE `user_tokens`;
TRUNCATE TABLE `users`;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Insert Users (Password: password123)
-- Hash: $2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK
INSERT INTO `users` (`id`, `name`, `email`, `phone`, `password_hash`, `role`, `account_status`) VALUES
(1, 'Rajesh Mehta', 'rajesh@rentmate.ai', '+91 98230 11223', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'landlord', 'active'),
(2, 'Aarav Shah', 'aarav@rentmate.ai', '+91 98765 43210', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'tenant', 'active'),
(3, 'Neha Kulkarni', 'neha@rentmate.ai', '+91 98220 45167', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'tenant', 'active'),
(4, 'Kabir Sethi', 'kabir@rentmate.ai', '+91 98901 72345', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'tenant', 'active');

-- 1b. Insert Default Active Tokens for Seed Users (Valid through 2030)
INSERT INTO `user_tokens` (`user_id`, `token_hash`, `device_info`, `expires_at`, `revoked`) VALUES
(1, '3138bb9bc78df27c473ecfd1410f7bd45ebac1f59cf3ff9cfe4db77aab7aedd3', 'Default Seed Landlord Client', '2030-01-01 00:00:00', 0),
(2, '4f2e8d65483c641648cdb374ae9d8abd368d269e4ddffe092a8237b8162cddd6', 'Default Seed Tenant Client', '2030-01-01 00:00:00', 0),
(3, '79bd7d7fd684b399857c582b1b7172ddf277d4fe1b027ec52b28da3ae381e675', 'Default Seed Tenant Client', '2030-01-01 00:00:00', 0),
(4, 'f435f2420b50c70ec80865cf8e20b169874165fb8576b48633caf2a8176d2e4a', 'Default Seed Tenant Client', '2030-01-01 00:00:00', 0);

-- 2. Insert Properties
INSERT INTO `properties` (`id`, `landlord_id`, `title`, `address`, `city`, `unit_number`, `rent_amount`, `deposit_amount`, `description`, `status`) VALUES
(1, 1, 'Green Residency', 'Flat 204, Baner Road, Pune', 'Pune', 'Flat 204', 15000.00, 45000.00, 'Modern 2BHK apartment with modular kitchen, private balcony, and covered parking.', 'Occupied'),
(2, 1, 'Maple Heights', 'Flat 302, Wakad, Pune', 'Pune', 'Flat 302', 15000.00, 45000.00, 'Spacious 2BHK with clubhouse amenities, solar water heater, and 24/7 security.', 'Vacant'),
(3, 1, 'Oak Residency', 'Flat 101, Aundh, Pune', 'Pune', 'Flat 101', 15000.00, 45000.00, 'Well-lit 1BHK ground floor apartment near university circle with garden view.', 'Occupied'),
(4, 1, 'Sunrise Apartments', 'Flat 402, Kothrud, Pune', 'Pune', 'Flat 402', 15000.00, 45000.00, 'Top-floor 2BHK with panoramic cityscape views, reserved parking, and piped gas.', 'Occupied');

-- 3. Insert Property Images
INSERT INTO `property_images` (`property_id`, `image_path`, `caption`, `is_primary`) VALUES
(1, 'uploads/properties/green_residency_1.jpg', 'Living Room', 1),
(2, 'uploads/properties/maple_heights_1.jpg', 'Balcony View', 1),
(3, 'uploads/properties/oak_residency_1.jpg', 'Master Bedroom', 1),
(4, 'uploads/properties/sunrise_apartments_1.jpg', 'Kitchen Area', 1);

-- 4. Insert Leases
INSERT INTO `leases` (`id`, `property_id`, `tenant_id`, `landlord_id`, `start_date`, `end_date`, `rent_amount`, `deposit_amount`, `agreement_status`) VALUES
(1, 1, 2, 1, '2026-10-01', '2027-09-30', 15000.00, 45000.00, 'Active'),
(2, 3, 3, 1, '2026-09-01', '2027-08-31', 15000.00, 45000.00, 'Active'),
(3, 4, 4, 1, '2026-07-01', '2027-06-30', 15000.00, 45000.00, 'Active');

-- 5. Insert Payments
INSERT INTO `payments` (`id`, `lease_id`, `tenant_id`, `landlord_id`, `amount`, `payment_method`, `transaction_reference`, `payment_status`, `due_date`, `paid_at`) VALUES
(1, 1, 2, 1, 15000.00, 'UPI', 'TXN-UPI-20261005-98214', 'Paid', '2026-10-05', '2026-10-05 14:32:00'),
(2, 2, 3, 1, 15000.00, 'UPI', NULL, 'Overdue', '2026-10-05', NULL),
(3, 3, 4, 1, 15000.00, 'Net Banking', NULL, 'Overdue', '2026-10-05', NULL),
(4, 1, 2, 1, 15000.00, 'UPI', NULL, 'Pending', '2026-11-05', NULL);

-- 6. Insert Digital Rent Receipt for Payment #1
INSERT INTO `rent_receipts` (`payment_id`, `receipt_number`, `issue_date`, `tenant_name`, `landlord_name`, `property_details`, `amount`, `payment_method`, `transaction_id`, `notes`) VALUES
(1, 'REC-2026-10-0084', '2026-10-05', 'Aarav Shah', 'Rajesh Mehta', 'Green Residency · Flat 204, Baner Road, Pune', 15000.00, 'UPI (Google Pay)', 'TXN-UPI-20261005-98214', 'October 2026 rent payment verified and credited.');

-- 7. Insert Maintenance Requests
INSERT INTO `maintenance_requests` (`id`, `request_code`, `property_id`, `tenant_id`, `landlord_id`, `title`, `category`, `description`, `priority`, `status`, `note`) VALUES
(1, 'RM-M1003', 1, 2, 1, 'Kitchen Tap Leakage', 'Plumbing', 'Tap drips continuously, even when fully closed. Water is pooling around the sink basin.', 'Medium', 'Repair Scheduled', 'Plumber visit scheduled for tomorrow, 10–11 AM.'),
(2, 'RM-M1002', 1, 2, 1, 'Bedroom Door Lock', 'Carpentry', 'Bedroom door lock is jammed and hard to turn.', 'Low', 'Completed', 'Lock replaced on 27 September.');

-- 8. Insert Maintenance Update Logs
INSERT INTO `maintenance_updates` (`request_id`, `status`, `update_note`, `updated_by_user_id`) VALUES
(1, 'Submitted', 'Request submitted by tenant Aarav Shah.', 2),
(1, 'Acknowledged', 'Landlord acknowledged the plumbing request.', 1),
(1, 'Repair Scheduled', 'Plumber visit confirmed for 10-11 AM tomorrow.', 1),
(2, 'Submitted', 'Door lock issue submitted.', 2),
(2, 'Acknowledged', 'Carpenter assigned to inspect lock.', 1),
(2, 'Repair Scheduled', 'Carpenter visit scheduled.', 1),
(2, 'Visit & Resolution', 'New latch and handle installed.', 1),
(2, 'Completed', 'Door lock tested and marked resolved.', 1);

-- 9. Insert Conversations
INSERT INTO `conversations` (`id`, `property_id`, `landlord_id`, `tenant_id`, `title`, `category`, `last_message`, `last_message_at`) VALUES
(1, 1, 1, 2, 'Rajesh Mehta', 'Landlord · Maintenance', 'Of course. I will cover the repair. The plumber will visit tomorrow, 10-11 AM.', '2026-10-06 16:25:00'),
(2, 1, 1, 2, 'Rajesh Mehta', 'Landlord · October rent', 'Received ₹15,000. Thank you, Aarav!', '2026-10-05 14:35:00'),
(3, 1, 1, 2, 'Rajesh Mehta', 'Landlord · Green Residency', 'Your agreement is valid until Sep 2027.', '2026-10-01 11:00:00'),
(4, 1, 1, 2, 'Rajesh Mehta', 'Landlord · Door lock repair', 'Glad the new lock is working well.', '2026-09-27 18:20:00');

-- 10. Insert Messages
INSERT INTO `messages` (`conversation_id`, `sender_id`, `message_text`, `is_read`, `created_at`) VALUES
(1, 2, 'Hi Rajesh, any update on the leaking kitchen tap?', 1, '2026-10-06 16:10:00'),
(1, 1, 'Hi Aarav, the plumber can visit tomorrow, 7 October, between 10 and 11 AM.', 1, '2026-10-06 16:20:00'),
(1, 2, 'That works. I will be home. Please ask him to call before arriving.', 1, '2026-10-06 16:22:00'),
(1, 1, 'Of course. I will cover the repair. The plumber will visit tomorrow, 10-11 AM. I have updated your request.', 0, '2026-10-06 16:25:00');

-- 11. Insert Notifications
INSERT INTO `notifications` (`user_id`, `title`, `message`, `type`, `is_read`) VALUES
(2, 'Repair Scheduled', 'Plumber visit scheduled for Oct 7, 10–11 AM.', 'maintenance', 0),
(2, 'Rent Payment Received', 'Your rent payment of ₹15,000 was confirmed.', 'payment', 1),
(1, 'Rent Overdue Alert', 'Neha Kulkarni rent for Oak Residency is overdue.', 'payment', 0);


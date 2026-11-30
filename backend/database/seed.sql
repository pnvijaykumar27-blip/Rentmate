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
INSERT INTO `properties` (`id`, `landlord_id`, `landlord_name`, `landlord_phone`, `title`, `address`, `city`, `unit_number`, `property_type`, `bhk`, `bathrooms`, `area_sqft`, `rent_amount`, `deposit_amount`, `furnishing`, `parking`, `description`, `amenities`, `primary_image_url`, `status`, `is_demo`) VALUES
(1, 1, 'Rajesh Mehta', '+91 98230 11223', 'Green Residency', 'Flat 204, Baner Road, Pune', 'Pune', 'Flat 204', 'Apartment', 2, 2, 1150.00, 15000.00, 45000.00, 'Semi-Furnished', 'Covered', 'Modern 2BHK apartment with modular kitchen, private balcony, and covered parking.', 'Lift, Power Backup, Security, Covered Parking', 'uploads/properties/green_residency_1.jpg', 'Occupied', 0),
(2, 1, 'Rajesh Mehta', '+91 98230 11223', 'Maple Heights', 'Flat 302, Wakad, Pune', 'Pune', 'Flat 302', 'Apartment', 2, 2, 1050.00, 15000.00, 45000.00, 'Semi-Furnished', 'Covered', 'Spacious 2BHK with clubhouse amenities, solar water heater, and 24/7 security.', 'Clubhouse, Security, Water Heater, Lift', 'uploads/properties/maple_heights_1.jpg', 'Vacant', 0),
(3, 1, 'Rajesh Mehta', '+91 98230 11223', 'Oak Residency', 'Flat 101, Aundh, Pune', 'Pune', 'Flat 101', 'Apartment', 1, 1, 650.00, 15000.00, 45000.00, 'Semi-Furnished', 'Open', 'Well-lit 1BHK ground floor apartment near university circle with garden view.', 'Garden View, Two Wheeler Parking', 'uploads/properties/oak_residency_1.jpg', 'Occupied', 0),
(4, 1, 'Rajesh Mehta', '+91 98230 11223', 'Sunrise Apartments', 'Flat 402, Kothrud, Pune', 'Pune', 'Flat 402', 'Apartment', 2, 2, 1100.00, 15000.00, 45000.00, 'Semi-Furnished', 'Covered', 'Top-floor 2BHK with panoramic cityscape views, reserved parking, and piped gas.', 'Reserved Parking, Piped Gas, Lift', 'uploads/properties/sunrise_apartments_1.jpg', 'Occupied', 0),
(5, 1, 'S. Ramanathan [DEMO MANAGER]', '+91 98401 00001', 'Poonamallee Green Residency [DEMO LISTING]', 'Trunk Road, Poonamallee', 'Chennai', 'Flat 201', 'Apartment', 2, 2, 950.00, 18000.00, 54000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Well-ventilated 2 BHK apartment near Poonamallee Bus Terminus. Modular kitchen, private balcony, inverter wiring.', 'Lift, Power Backup, 24x7 Security, Water Supply, Covered Parking', 'uploads/properties/demo_chennai_1.jpg', 'Vacant', 1),
(6, 1, 'K. Sundaram [DEMO MANAGER]', '+91 98401 00002', 'Trunk Road Garden House [DEMO LISTING]', 'Trunk Road, Poonamallee', 'Chennai', 'House 12', 'House', 1, 1, 600.00, 9000.00, 27000.00, 'Unfurnished', 'Open', '[DEMO LISTING - For project demonstration only] Affordable 1 BHK independent house in peaceful residential zone of Poonamallee with 24hr water.', 'Independent Water, Private Entrance, Two Wheeler Parking', 'uploads/properties/demo_chennai_2.jpg', 'Vacant', 1),
(7, 1, 'M. Priya [DEMO MANAGER]', '+91 98401 00003', 'Poonamallee Grand Heights [DEMO LISTING]', 'Bypass Road, Poonamallee', 'Chennai', 'Flat 504', 'Apartment', 3, 3, 1400.00, 30000.00, 90000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Premium 3 BHK apartment in gated society with swimming pool, gym, play area and clubhouse.', 'Lift, Gym, Swimming Pool, Clubhouse, Power Backup, 24x7 Security', 'uploads/properties/demo_chennai_3.jpg', 'Vacant', 1),
(8, 1, 'A. Venkatesh [DEMO MANAGER]', '+91 98401 00004', 'Usman Road Emerald Suites [DEMO LISTING]', 'Usman Road, T. Nagar', 'Chennai', 'Flat 302', 'Apartment', 2, 2, 900.00, 30000.00, 90000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Elegant 2 BHK apartment in prime T. Nagar. 5 mins walk to Mambalam railway station, shopping and metro.', 'Lift, Power Backup, 24x7 Security, CCTV, Covered Parking', 'uploads/properties/demo_chennai_4.jpg', 'Vacant', 1),
(9, 1, 'R. Meenakshi [DEMO MANAGER]', '+91 98401 00005', 'Ranganathan Luxury Studio [DEMO LISTING]', 'Ranganathan Street, T. Nagar', 'Chennai', 'Studio 104', 'Apartment', 1, 1, 600.00, 19000.00, 57000.00, 'Furnished', 'Open', '[DEMO LISTING - For project demonstration only] Fully furnished 1 BHK apartment with AC, smart TV, queen bed, refrigerator, microwave and Wi-Fi.', 'Fully Furnished, AC, Smart TV, Wi-Fi Ready, Lift, Security', 'uploads/properties/demo_chennai_5.jpg', 'Vacant', 1),
(10, 1, 'D. Karthik [DEMO MANAGER]', '+91 98401 00006', 'Panagal Royal Residency [DEMO LISTING]', 'Panagal Park, T. Nagar', 'Chennai', 'Flat 601', 'Apartment', 3, 3, 1300.00, 55000.00, 165000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Ultra-luxury 3 BHK apartment overlooking Panagal Park with marble flooring and twin car parking.', 'Twin Covered Parking, Gym, Lift, 100% Power Backup, Security', 'uploads/properties/demo_chennai_6.jpg', 'Vacant', 1),
(11, 1, 'V. Rajesh [DEMO MANAGER]', '+91 98401 00007', 'Shanthi Colony View Apartment [DEMO LISTING]', 'Shanthi Colony, Anna Nagar', 'Chennai', 'Flat 204', 'Apartment', 2, 2, 1200.00, 25000.00, 75000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Serene 2 BHK apartment in prime Shanthi Colony near gourmet dining, shopping, hospitals and schools.', 'Lift, Covered Parking, Security, Power Backup, Garden', 'uploads/properties/demo_chennai_7.jpg', 'Vacant', 1),
(12, 1, 'N. Lakshmi [DEMO MANAGER]', '+91 98401 00008', 'Anna Nagar West Compact Flat [DEMO LISTING]', '2nd Avenue, Anna Nagar', 'Chennai', 'Flat 102', 'Apartment', 1, 1, 614.00, 14000.00, 42000.00, 'Unfurnished', 'Open', '[DEMO LISTING - For project demonstration only] Well-maintained 1 BHK flat on 2nd Avenue with separate utility balcony and easy metro access.', '24hr Water, Two Wheeler Parking, Security, Balcony', 'uploads/properties/demo_chennai_8.jpg', 'Vacant', 1),
(13, 1, 'B. Suresh [DEMO MANAGER]', '+91 98401 00009', 'Anna Nagar Tower Premium Residence [DEMO LISTING]', '12th Main Road, Anna Nagar', 'Chennai', 'Flat 402', 'Apartment', 3, 3, 1400.00, 50000.00, 150000.00, 'Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Premium fully furnished 3 BHK home near Tower Park with Italian modular kitchen and leather sofas.', 'Fully Furnished, Central AC, Gym, Swimming Pool, Lift, 2 Car Parking', 'uploads/properties/demo_chennai_9.jpg', 'Vacant', 1),
(14, 1, 'T. Annamalai [DEMO MANAGER]', '+91 98401 00010', 'Gandhi Road Cozy House [DEMO LISTING]', 'Gandhi Road, West Tambaram', 'Chennai', 'Ground Floor', 'House', 1, 1, 800.00, 12000.00, 36000.00, 'Unfurnished', 'Open', '[DEMO LISTING - For project demonstration only] Independent 1 BHK ground floor house with garden space, independent borewell, and peaceful atmosphere.', 'Private Garden, Independent Borewell, Two Wheeler Parking', 'uploads/properties/demo_chennai_10.jpg', 'Vacant', 1),
(15, 1, 'G. Revathi [DEMO MANAGER]', '+91 98401 00011', 'Mudichur Greens House [DEMO LISTING]', 'Mudichur Road, West Tambaram', 'Chennai', 'House 7B', 'House', 2, 2, 900.00, 16000.00, 48000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Modern 2 BHK house near Mudichur Road and Outer Ring Road with covered porch and terrace access.', 'Covered Parking, Private Terrace Access, Inverter Backup', 'uploads/properties/demo_chennai_11.jpg', 'Vacant', 1),
(16, 1, 'C. Balaji [DEMO MANAGER]', '+91 98401 00012', 'West Tambaram Lakeside Villa [DEMO LISTING]', 'Lake View Street, West Tambaram', 'Chennai', 'Villa 3', 'House', 3, 3, 1700.00, 18000.00, 54000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Expansive 3 BHK independent house near lakeside with 3 attached baths, terrace and covered car parking.', 'Private Terrace, Covered Car Parking, 24x7 Security, Garden', 'uploads/properties/demo_chennai_12.jpg', 'Vacant', 1),
(17, 1, 'J. Murugan [DEMO MANAGER]', '+91 98401 00013', 'GST Road Independent Haven [DEMO LISTING]', 'GST Road, Tambaram', 'Chennai', 'House 44', 'House', 2, 2, 800.00, 15000.00, 45000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Independent 2 BHK house with easy access to GST Road and Tambaram Railway Junction with covered parking.', 'Covered Parking, Rainwater Harvesting, Inverter Wiring, 24hr Water', 'uploads/properties/demo_chennai_13.jpg', 'Vacant', 1),
(18, 1, 'E. Sangeetha [DEMO MANAGER]', '+91 98401 00014', 'Tambaram Sanatorium Sky Suites [DEMO LISTING]', 'Sanatorium Road, Tambaram', 'Chennai', 'Flat 305', 'Apartment', 2, 2, 900.00, 15000.00, 45000.00, 'Semi-Furnished', 'Covered', '[DEMO LISTING - For project demonstration only] Modern 2 BHK apartment close to MEPZ SEZ, railway station and hospitals. Excellent ventilation.', 'Lift, Power Backup, Gym, 24x7 Security, Covered Parking', 'uploads/properties/demo_chennai_14.jpg', 'Vacant', 1),
(19, 1, 'P. Muthukumar [DEMO MANAGER]', '+91 98401 00015', 'East Tambaram Budget Cottage [DEMO LISTING]', 'Velachery Main Road, Tambaram', 'Chennai', 'Ground Floor', 'House', 1, 1, 500.00, 8000.00, 24000.00, 'Unfurnished', 'Open', '[DEMO LISTING - For project demonstration only] Budget-friendly 1 BHK home close to Madras Christian College (MCC) and bus stop.', '24hr Water, Two Wheeler Parking, Separate EB Meter', 'uploads/properties/demo_chennai_15.jpg', 'Vacant', 1);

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


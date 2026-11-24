<?php
require_once __DIR__ . '/backend/config/database.php';
$pdo = Database::getConnection();

echo "Running Safe Seeding without truncating user table...\n";

// 1. Seed Users with INSERT IGNORE so existing users are preserved
$users = [
    [1, 'Rajesh Mehta', 'rajesh@rentmate.ai', '9823011223', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'landlord'],
    [2, 'Aarav Shah', 'aarav@rentmate.ai', '9876543210', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'tenant'],
    [3, 'Neha Kulkarni', 'neha@rentmate.ai', '9822045167', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'tenant'],
    [4, 'Kabir Sethi', 'kabir@rentmate.ai', '9890172345', '$2y$10$wZhpUe6B.uUyiaab9SHz0eqyzvUFXULZe17E4bvcOE.REvcS3sqyK', 'tenant']
];

$stmtUser = $pdo->prepare("INSERT IGNORE INTO users (id, name, email, phone, password_hash, role, account_status) VALUES (?, ?, ?, ?, ?, ?, 'active')");
foreach ($users as $u) {
    $stmtUser->execute($u);
}
echo "Seeded users inserted.\n";

// 2. Seed Properties with INSERT IGNORE
$properties = [
    [1, 1, 'Green Residency', 'Flat 204, Baner Road, Pune', 'Pune', 'Flat 204', 15000.00, 45000.00, 'Modern 2BHK apartment with modular kitchen, private balcony, and covered parking.', 'Occupied'],
    [2, 1, 'Maple Heights', 'Flat 302, Wakad, Pune', 'Pune', 'Flat 302', 15000.00, 45000.00, 'Spacious 2BHK with clubhouse amenities, solar water heater, and 24/7 security.', 'Vacant'],
    [3, 1, 'Oak Residency', 'Flat 101, Aundh, Pune', 'Pune', 'Flat 101', 15000.00, 45000.00, 'Well-lit 1BHK ground floor apartment near university circle with garden view.', 'Occupied'],
    [4, 1, 'Sunrise Apartments', 'Flat 402, Kothrud, Pune', 'Pune', 'Flat 402', 15000.00, 45000.00, 'Top-floor 2BHK with panoramic cityscape views, reserved parking, and piped gas.', 'Occupied']
];

$stmtProp = $pdo->prepare("INSERT IGNORE INTO properties (id, landlord_id, title, address, city, unit_number, rent_amount, deposit_amount, description, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
foreach ($properties as $p) {
    $stmtProp->execute($p);
}
echo "Seeded properties inserted.\n";

// 3. Seed Leases with INSERT IGNORE
$leases = [
    [1, 1, 2, 1, '2026-10-01', '2027-09-30', 15000.00, 45000.00, 'Active'],
    [2, 3, 3, 1, '2026-09-01', '2027-08-31', 15000.00, 45000.00, 'Active'],
    [3, 4, 4, 1, '2026-07-01', '2027-06-30', 15000.00, 45000.00, 'Active']
];

$stmtLease = $pdo->prepare("INSERT IGNORE INTO leases (id, property_id, tenant_id, landlord_id, start_date, end_date, rent_amount, deposit_amount, agreement_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
foreach ($leases as $l) {
    $stmtLease->execute($l);
}
echo "Seeded leases inserted.\n";

// 4. Seed Payments with INSERT IGNORE
$payments = [
    [1, 1, 2, 1, 15000.00, 'UPI', 'TXN-UPI-20261005-98214', 'Paid', '2026-10-05', '2026-10-05 14:32:00'],
    [2, 2, 3, 1, 15000.00, 'UPI', null, 'Overdue', '2026-10-05', null],
    [3, 3, 4, 1, 15000.00, 'Net Banking', null, 'Overdue', '2026-10-05', null],
    [4, 1, 2, 1, 15000.00, 'UPI', null, 'Pending', '2026-11-05', null]
];

$stmtPayment = $pdo->prepare("INSERT IGNORE INTO payments (id, lease_id, tenant_id, landlord_id, amount, payment_method, transaction_reference, payment_status, due_date, paid_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
foreach ($payments as $pay) {
    $stmtPayment->execute($pay);
}
echo "Seeded payments inserted.\n";

// 5. Seed Receipts with INSERT IGNORE
$receipts = [
    [1, 1, 'REC-20261005-001', '2026-10-05', 'Aarav Shah', 'Rajesh Mehta', 'Green Residency, Flat 204', 15000.00, 'UPI', 'TXN-UPI-20261005-98214', 'October 2026 Rent Payment']
];

$stmtRec = $pdo->prepare("INSERT IGNORE INTO rent_receipts (id, payment_id, receipt_number, issue_date, tenant_name, landlord_name, property_details, amount, payment_method, transaction_id, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
foreach ($receipts as $r) {
    $stmtRec->execute($r);
}
echo "Seeded receipts inserted.\n";

// 6. Seed Conversations & Messages
$pdo->exec("INSERT IGNORE INTO conversations (id, property_id, landlord_id, tenant_id, title, category, last_message, last_message_at) VALUES (1, 1, 1, 2, 'Green Residency - Flat 204', 'General', 'Hello Aarav, your October rent receipt is ready.', '2026-10-05 15:00:00')");
$pdo->exec("INSERT IGNORE INTO messages (id, conversation_id, sender_id, message_text, is_read, created_at) VALUES (1, 1, 1, 'Hello Aarav, your October rent receipt is ready.', 1, '2026-10-05 15:00:00')");

// 7. Seed Maintenance Requests
$pdo->exec("INSERT IGNORE INTO maintenance_requests (id, request_code, property_id, tenant_id, landlord_id, category, title, description, priority, status, created_at) VALUES (1, 'REQ-202610-001', 1, 2, 1, 'Plumbing', 'Kitchen sink faucet leak', 'The cold water tap under the sink is dripping continuously.', 'Medium', 'Submitted', '2026-10-06 09:30:00')");

echo "Safe seeding complete!\n";

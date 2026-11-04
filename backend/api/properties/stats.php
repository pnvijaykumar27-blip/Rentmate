<?php
// RentMate AI - Landlord Portfolio Statistics API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$landlordId = (int)$currentUser['id'];
$pdo = Database::getConnection();

// Property counts
$stmt = $pdo->prepare("
    SELECT 
        COUNT(*) AS total_properties,
        SUM(CASE WHEN status = 'Occupied' THEN 1 ELSE 0 END) AS occupied_properties,
        SUM(CASE WHEN status = 'Vacant' THEN 1 ELSE 0 END) AS vacant_properties
    FROM properties
    WHERE landlord_id = :landlord_id
");
$stmt->execute(['landlord_id' => $landlordId]);
$propStats = $stmt->fetch();

// Pending / Overdue Rent sum
$payStmt = $pdo->prepare("
    SELECT 
        COALESCE(SUM(amount), 0) AS pending_rent_total,
        COUNT(CASE WHEN payment_status IN ('Pending', 'Overdue') THEN 1 END) AS pending_payments_count
    FROM payments
    WHERE landlord_id = :landlord_id AND payment_status IN ('Pending', 'Overdue')
");
$payStmt->execute(['landlord_id' => $landlordId]);
$payStats = $payStmt->fetch();

// Collected Rent this month
$collectedStmt = $pdo->prepare("
    SELECT COALESCE(SUM(amount), 0) AS collected_rent_total
    FROM payments
    WHERE landlord_id = :landlord_id AND payment_status = 'Paid'
");
$collectedStmt->execute(['landlord_id' => $landlordId]);
$collectedStats = $collectedStmt->fetch();

send_success('Landlord portfolio statistics retrieved.', [
    'totalProperties' => (int)($propStats['total_properties'] ?? 0),
    'occupiedProperties' => (int)($propStats['occupied_properties'] ?? 0),
    'vacantProperties' => (int)($propStats['vacant_properties'] ?? 0),
    'pendingRent' => '₹' . number_format((float)($payStats['pending_rent_total'] ?? 0)),
    'pendingRentAmount' => (float)($payStats['pending_rent_total'] ?? 0),
    'collectedRent' => '₹' . number_format((float)($collectedStats['collected_rent_total'] ?? 0)),
    'collectedRentAmount' => (float)($collectedStats['collected_rent_total'] ?? 0)
]);


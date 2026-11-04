<?php
// RentMate AI - Current User Profile API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];
$pdo = Database::getConnection();

// Fetch fresh details from database
$stmt = $pdo->prepare("
    SELECT id, name, email, phone, role, account_status, profile_image, latitude, longitude, city, area, address
    FROM users
    WHERE id = :id
    LIMIT 1
");
$stmt->execute(['id' => $userId]);
$user = $stmt->fetch();

if (!$user) {
    send_error('User not found.', 404);
}

// Fetch active lease info if tenant
$leaseInfo = null;
if ($user['role'] === 'tenant') {
    $leaseStmt = $pdo->prepare("
        SELECT l.id AS lease_id, l.rent_amount, l.end_date, l.agreement_status,
               p.title AS property_name, p.address AS unit_details,
               landlord.name AS landlord_name
        FROM leases l
        INNER JOIN properties p ON l.property_id = p.id
        INNER JOIN users landlord ON l.landlord_id = landlord.id
        WHERE l.tenant_id = :tenant_id AND l.agreement_status = 'Active'
        ORDER BY l.id DESC
        LIMIT 1
    ");
    $leaseStmt->execute(['tenant_id' => $userId]);
    $leaseInfo = $leaseStmt->fetch() ?: null;
}

$userData = [
    'id' => (string)$user['id'],
    'name' => $user['name'],
    'email' => $user['email'],
    'phone' => $user['phone'],
    'role' => strtoupper($user['role']),
    'profileImage' => $user['profile_image'] ?? '',
    'latitude' => $user['latitude'] !== null ? (float)$user['latitude'] : null,
    'longitude' => $user['longitude'] !== null ? (float)$user['longitude'] : null,
    'city' => $user['city'] ?? '',
    'area' => $user['area'] ?? '',
    'address' => $user['address'] ?? '',
    'propertyName' => $leaseInfo['property_name'] ?? '',
    'unitDetails' => $leaseInfo['unit_details'] ?? '',
    'monthlyRent' => isset($leaseInfo['rent_amount']) ? '₹' . number_format((float)$leaseInfo['rent_amount']) : '',
    'leaseEnds' => isset($leaseInfo['end_date']) ? date('d F Y', strtotime($leaseInfo['end_date'])) : '',
    'landlordName' => $leaseInfo['landlord_name'] ?? ''
];

send_success('Profile retrieved.', [
    'user' => $userData
]);


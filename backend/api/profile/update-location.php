<?php
// RentMate AI - Update User Location API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];
$pdo = Database::getConnection();

$input = get_request_data();

$latitude = isset($input['latitude']) && is_numeric($input['latitude']) ? (float)$input['latitude'] : null;
$longitude = isset($input['longitude']) && is_numeric($input['longitude']) ? (float)$input['longitude'] : null;
$city = trim((string)($input['city'] ?? ''));
$area = trim((string)($input['area'] ?? ''));
$address = trim((string)($input['address'] ?? ''));

// At least one location parameter should be provided
if ($latitude === null && $longitude === null && empty($city) && empty($area) && empty($address)) {
    send_error('At least one location field (coordinates, city, area, or address) must be provided.', 400);
}

// Update database record
$updateStmt = $pdo->prepare("
    UPDATE users 
    SET latitude = :latitude,
        longitude = :longitude,
        city = :city,
        area = :area,
        address = :address
    WHERE id = :id
");
$updateStmt->execute([
    'latitude'  => $latitude,
    'longitude' => $longitude,
    'city'      => $city ?: null,
    'area'      => $area ?: null,
    'address'   => $address ?: null,
    'id'        => $userId
]);

audit_log($userId, 'LOCATION_UPDATED', 'users', $userId, sprintf("Updated location to %s, %s (%.6f, %.6f)", $city, $area, (float)$latitude, (float)$longitude));

// Fetch updated full user details
$stmt = $pdo->prepare("
    SELECT id, name, email, phone, role, account_status, profile_image, latitude, longitude, city, area, address
    FROM users
    WHERE id = :id
    LIMIT 1
");
$stmt->execute(['id' => $userId]);
$user = $stmt->fetch();

$userData = [
    'id'           => (string)$user['id'],
    'name'         => $user['name'],
    'email'        => $user['email'],
    'phone'        => $user['phone'],
    'role'         => strtoupper($user['role']),
    'profileImage' => $user['profile_image'] ?? '',
    'latitude'     => $user['latitude'] !== null ? (float)$user['latitude'] : null,
    'longitude'    => $user['longitude'] !== null ? (float)$user['longitude'] : null,
    'city'         => $user['city'] ?? '',
    'area'         => $user['area'] ?? '',
    'address'      => $user['address'] ?? ''
];

send_success('Location updated successfully.', [
    'user' => $userData
]);

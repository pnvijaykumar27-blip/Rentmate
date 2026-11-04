<?php
// RentMate AI - Update User Profile API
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

$name = trim((string)($input['name'] ?? ''));
$phone = trim((string)($input['phone'] ?? ''));
$city = trim((string)($input['city'] ?? ''));
$area = trim((string)($input['area'] ?? ''));
$address = trim((string)($input['address'] ?? ''));

// Fetch current user
$stmt = $pdo->prepare("SELECT * FROM users WHERE id = :id LIMIT 1");
$stmt->execute(['id' => $userId]);
$user = $stmt->fetch();
if (!$user) {
    send_error('User not found.', 404);
}

$finalName = !empty($name) ? $name : $user['name'];
$finalPhone = !empty($phone) ? $phone : $user['phone'];
$finalCity = $city !== '' ? $city : $user['city'];
$finalArea = $area !== '' ? $area : $user['area'];
$finalAddress = $address !== '' ? $address : $user['address'];

$updateStmt = $pdo->prepare("
    UPDATE users
    SET name = :name,
        phone = :phone,
        city = :city,
        area = :area,
        address = :address
    WHERE id = :id
");
$updateStmt->execute([
    'name'    => $finalName,
    'phone'   => $finalPhone,
    'city'    => $finalCity ?: null,
    'area'    => $finalArea ?: null,
    'address' => $finalAddress ?: null,
    'id'      => $userId
]);

audit_log($userId, 'PROFILE_UPDATED', 'users', $userId, 'Updated profile details');

$userData = [
    'id'           => (string)$userId,
    'name'         => $finalName,
    'email'        => $user['email'],
    'phone'        => $finalPhone,
    'role'         => strtoupper($user['role']),
    'profileImage' => $user['profile_image'] ?? '',
    'latitude'     => $user['latitude'] !== null ? (float)$user['latitude'] : null,
    'longitude'    => $user['longitude'] !== null ? (float)$user['longitude'] : null,
    'city'         => $finalCity ?? '',
    'area'         => $finalArea ?? '',
    'address'      => $finalAddress ?? ''
];

send_success('Profile updated successfully.', [
    'user' => $userData
]);

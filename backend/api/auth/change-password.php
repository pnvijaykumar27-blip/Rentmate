<?php
// RentMate AI - Secure Change Password API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

// 1. Authenticate user
$currentUser = require_auth();
$userId = (int)$currentUser['id'];

// 2. Validate input parameters
$input = get_request_data();
$currentPassword = (string)($input['current_password'] ?? '');
$newPassword = (string)($input['new_password'] ?? '');
$confirmPassword = (string)($input['confirm_password'] ?? '');

if (empty($currentPassword)) {
    send_error('Current password is required.', 400);
}

if (empty($newPassword)) {
    send_error('New password is required.', 400);
}

if (strlen($newPassword) < 6) {
    send_error('New password must be at least 6 characters long.', 400);
}

if (!empty($confirmPassword) && $newPassword !== $confirmPassword) {
    send_error('New password and confirmation password do not match.', 400);
}

// 3. Verify current password securely from MySQL database
$pdo = Database::getConnection();
$stmt = $pdo->prepare("SELECT id, password_hash FROM users WHERE id = :id LIMIT 1");
$stmt->execute(['id' => $userId]);
$user = $stmt->fetch();

if (!$user || !password_verify($currentPassword, (string)$user['password_hash'])) {
    send_error('Current password is incorrect.', 401);
}

if ($currentPassword === $newPassword) {
    send_error('New password cannot be the same as your current password.', 400);
}

// 4. Hash new password with strong one-way cryptographic algorithm (never plain-text)
$newPasswordHash = password_hash($newPassword, PASSWORD_DEFAULT);

// 5. Update user password in MySQL
$updateStmt = $pdo->prepare("
    UPDATE users 
    SET password_hash = :new_hash, updated_at = NOW() 
    WHERE id = :id
");
$updateStmt->execute([
    'new_hash' => $newPasswordHash,
    'id' => $userId
]);

audit_log($userId, 'USER_PASSWORD_CHANGE', 'users', $userId, 'User changed password successfully');

send_success('Password updated successfully.');

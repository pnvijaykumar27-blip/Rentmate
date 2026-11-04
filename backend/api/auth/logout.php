<?php
// RentMate AI - Logout & Token Revocation API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$pdo = Database::getConnection();

// Revoke the current token
$stmt = $pdo->prepare("UPDATE user_tokens SET revoked = 1 WHERE id = :id");
$stmt->execute(['id' => $currentUser['token_id']]);

audit_log($currentUser['id'], 'USER_LOGOUT', 'user_tokens', $currentUser['token_id'], 'Token revoked');

send_success('Logged out successfully.');


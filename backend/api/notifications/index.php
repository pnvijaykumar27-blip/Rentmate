<?php
// RentMate AI - Notifications List API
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

$stmt = $pdo->prepare("
    SELECT id, title, message, type, is_read, created_at
    FROM notifications
    WHERE user_id = :user_id
    ORDER BY created_at DESC
    LIMIT 50
");
$stmt->execute(['user_id' => $userId]);
$notifications = $stmt->fetchAll();

send_success('Notifications retrieved.', [
    'notifications' => $notifications
]);


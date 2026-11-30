<?php
// RentMate AI - Toggle Property Favorite API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];
$input = json_decode(file_get_contents('php://input'), true) ?: $_POST;
$propertyId = (int)($input['property_id'] ?? 0);

if ($propertyId <= 0) {
    send_error('Valid property_id is required.', 422);
}

$pdo = Database::getConnection();

$chk = $pdo->prepare("SELECT id FROM user_favorites WHERE user_id = :uid AND property_id = :pid LIMIT 1");
$chk->execute(['uid' => $userId, 'pid' => $propertyId]);
$existing = $chk->fetch();

if ($existing) {
    $pdo->prepare("DELETE FROM user_favorites WHERE id = :id")->execute(['id' => (int)$existing['id']]);
    send_success('Removed from favorites.', ['isFavorite' => false]);
} else {
    $pdo->prepare("INSERT INTO user_favorites (user_id, property_id) VALUES (:uid, :pid)")
        ->execute(['uid' => $userId, 'pid' => $propertyId]);
    send_success('Saved to favorites.', ['isFavorite' => true]);
}

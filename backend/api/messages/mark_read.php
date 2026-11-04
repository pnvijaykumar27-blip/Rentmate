<?php
// RentMate AI - Mark Messages as Read API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];

$input = get_request_data();
$conversationId = (int)($input['conversation_id'] ?? 0);

if ($conversationId <= 0) {
    send_error('Conversation ID required.', 400);
}

$pdo = Database::getConnection();

// Mark messages as read where sender is NOT the current user
$stmt = $pdo->prepare("
    UPDATE messages 
    SET is_read = 1 
    WHERE conversation_id = :conv_id AND sender_id != :user_id AND is_read = 0
");
$stmt->execute(['conv_id' => $conversationId, 'user_id' => $userId]);

send_success('Messages marked as read.');


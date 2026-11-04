<?php
// RentMate AI - Conversation Messages List API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];

$conversationId = isset($_GET['conversation_id']) ? (int)$_GET['conversation_id'] : 0;
$pdo = Database::getConnection();

if ($conversationId <= 0) {
    // Look up default conversation for current user
    $findStmt = $pdo->prepare("
        SELECT id FROM conversations 
        WHERE landlord_id = :uid OR tenant_id = :uid 
        ORDER BY last_message_at DESC 
        LIMIT 1
    ");
    $findStmt->execute(['uid' => $userId]);
    $conversationId = (int)$findStmt->fetchColumn();
}

if ($conversationId <= 0) {
    send_success('No conversations found.', ['messages' => []]);
}

// Verify membership in conversation
$convStmt = $pdo->prepare("
    SELECT * FROM conversations 
    WHERE id = :id AND (landlord_id = :uid OR tenant_id = :uid)
    LIMIT 1
");
$convStmt->execute(['id' => $conversationId, 'uid' => $userId]);
$conversation = $convStmt->fetch();

if (!$conversation) {
    send_error('Forbidden: Conversation not found or access denied.', 403);
}

$page = max(1, (int)($_GET['page'] ?? 1));
$limit = min(100, max(1, (int)($_GET['limit'] ?? 50)));
$offset = ($page - 1) * $limit;

$stmt = $pdo->prepare("
    SELECT m.id, m.sender_id, m.message_text, m.is_read, m.created_at,
           u.name AS sender_name
    FROM messages m
    INNER JOIN users u ON m.sender_id = u.id
    WHERE m.conversation_id = :conv_id
    ORDER BY m.created_at ASC
    LIMIT :limit OFFSET :offset
");
$stmt->bindValue(':conv_id', $conversationId, PDO::PARAM_INT);
$stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
$stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
$stmt->execute();
$rows = $stmt->fetchAll();

$formatted = array_map(function ($row) use ($userId) {
    $isFromMe = ((int)$row['sender_id'] === $userId);
    return [
        'id' => (string)$row['id'],
        'senderName' => $row['sender_name'],
        'text' => $row['message_text'],
        'time' => date('g:i A', strtotime($row['created_at'])),
        'isFromMe' => $isFromMe,
        'isRead' => (bool)$row['is_read']
    ];
}, $rows);

send_success('Messages retrieved.', [
    'conversationId' => $conversationId,
    'messages' => $formatted
]);


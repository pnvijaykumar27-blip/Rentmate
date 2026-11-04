<?php
// RentMate AI - Conversations List API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];
$isLandlord = ($currentUser['role'] === 'landlord');

$pdo = Database::getConnection();

// Select conversations where user is landlord or tenant
$sql = "
    SELECT c.*,
           ll.name AS landlord_name,
           t.name AS tenant_name,
           (
               SELECT COUNT(*) 
               FROM messages m 
               WHERE m.conversation_id = c.id 
                 AND m.sender_id != :uid_sender 
                 AND m.is_read = 0
           ) AS unread_count
    FROM conversations c
    INNER JOIN users ll ON c.landlord_id = ll.id
    INNER JOIN users t ON c.tenant_id = t.id
    WHERE c.landlord_id = :uid_ll OR c.tenant_id = :uid_tn
    ORDER BY c.last_message_at DESC
";

$stmt = $pdo->prepare($sql);
$stmt->execute([
    'uid_sender' => $userId,
    'uid_ll' => $userId,
    'uid_tn' => $userId
]);
$rows = $stmt->fetchAll();

$formatted = array_map(function ($row) use ($isLandlord) {
    // The other party's name
    $otherPartyName = $isLandlord ? $row['tenant_name'] : $row['landlord_name'];
    $words = explode(' ', trim($otherPartyName));
    $initials = '';
    foreach (array_slice($words, 0, 2) as $w) {
        $initials .= strtoupper(substr($w, 0, 1));
    }
    if (empty($initials)) {
        $initials = 'RM';
    }

    $timeFormatted = !empty($row['last_message_at']) ? date('g:i A', strtotime($row['last_message_at'])) : 'Recently';

    return [
        'id' => (string)$row['id'],
        'name' => $otherPartyName,
        'initials' => $initials,
        'category' => $row['category'] ?? 'General',
        'lastMessage' => $row['last_message'] ?? '',
        'time' => $timeFormatted,
        'unreadCount' => (int)$row['unread_count']
    ];
}, $rows);

send_success('Conversations retrieved.', [
    'conversations' => $formatted
]);

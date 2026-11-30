<?php
// RentMate AI - Send Message API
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
$text = trim($input['text'] ?? '');
$conversationId = (int)($input['conversation_id'] ?? 0);
$propertyId = (int)($input['property_id'] ?? 0);
$requestedLandlordId = (int)($input['landlord_id'] ?? 0);

if (empty($text)) {
    send_error('Message text cannot be empty.', 400);
}

$pdo = Database::getConnection();

if ($conversationId <= 0) {
    $targetLandlordId = $requestedLandlordId;
    if ($targetLandlordId <= 0 && $propertyId > 0) {
        $propStmt = $pdo->prepare("SELECT landlord_id FROM properties WHERE id = :pid LIMIT 1");
        $propStmt->execute(['pid' => $propertyId]);
        $targetLandlordId = (int)($propStmt->fetchColumn() ?: 0);
    }
    if ($targetLandlordId <= 0 && $currentUser['role'] === 'tenant') {
        $leaseStmt = $pdo->prepare("SELECT landlord_id, property_id FROM leases WHERE tenant_id = :tid AND agreement_status = 'Active' ORDER BY id DESC LIMIT 1");
        $leaseStmt->execute(['tid' => $userId]);
        $leaseRow = $leaseStmt->fetch();
        if ($leaseRow) {
            $targetLandlordId = (int)$leaseRow['landlord_id'];
            if ($propertyId <= 0) $propertyId = (int)$leaseRow['property_id'];
        }
    }

    if ($targetLandlordId > 0 && $currentUser['role'] === 'tenant') {
        $findStmt = $pdo->prepare("
            SELECT id, landlord_id, tenant_id FROM conversations
            WHERE landlord_id = :ll_id AND tenant_id = :tn_id
            ORDER BY last_message_at DESC
            LIMIT 1
        ");
        $findStmt->execute(['ll_id' => $targetLandlordId, 'tn_id' => $userId]);
        $conversation = $findStmt->fetch();
    } else {
        $findStmt = $pdo->prepare("
            SELECT id, landlord_id, tenant_id FROM conversations 
            WHERE landlord_id = :uid OR tenant_id = :uid 
            ORDER BY last_message_at DESC 
            LIMIT 1
        ");
        $findStmt->execute(['uid' => $userId]);
        $conversation = $findStmt->fetch();
    }

    if ($conversation) {
        $conversationId = (int)$conversation['id'];
    } else {
        if ($targetLandlordId <= 0) {
            $otherUserStmt = $pdo->query("SELECT id FROM users WHERE role = 'landlord' ORDER BY id ASC LIMIT 1");
            $targetLandlordId = (int)$otherUserStmt->fetchColumn() ?: 1;
        }
        $tenantId = $userId;
        $pid = $propertyId > 0 ? $propertyId : 1;

        $createConv = $pdo->prepare("
            INSERT INTO conversations (property_id, landlord_id, tenant_id, title, category, last_message)
            VALUES (:pid, :ll_id, :tn_id, 'Rental Chat', 'General', :msg)
        ");
        $createConv->execute(['pid' => $pid, 'll_id' => $targetLandlordId, 'tn_id' => $tenantId, 'msg' => $text]);
        $conversationId = (int)$pdo->lastInsertId();
    }
}

// Verify conversation membership
$verifyStmt = $pdo->prepare("
    SELECT * FROM conversations 
    WHERE id = :id AND (landlord_id = :uid_ll OR tenant_id = :uid_tn) 
    LIMIT 1
");
$verifyStmt->execute(['id' => $conversationId, 'uid_ll' => $userId, 'uid_tn' => $userId]);
$conversation = $verifyStmt->fetch();

if (!$conversation) {
    send_error('Forbidden: Conversation not found or access denied.', 403);
}

$recipientId = ($userId === (int)$conversation['landlord_id']) ? (int)$conversation['tenant_id'] : (int)$conversation['landlord_id'];

try {
    $pdo->beginTransaction();

    // 1. Insert message
    $now = date('Y-m-d H:i:s');
    $msgStmt = $pdo->prepare("
        INSERT INTO messages (conversation_id, sender_id, message_text, is_read, created_at)
        VALUES (:conv_id, :sender_id, :text, 0, :created_at)
    ");
    $msgStmt->execute([
        'conv_id' => $conversationId,
        'sender_id' => $userId,
        'text' => $text,
        'created_at' => $now
    ]);
    $messageId = (int)$pdo->lastInsertId();

    // 2. Update conversation last_message
    $updateConv = $pdo->prepare("
        UPDATE conversations 
        SET last_message = :msg, last_message_at = :now 
        WHERE id = :id
    ");
    $updateConv->execute([
        'msg' => $text,
        'now' => $now,
        'id' => $conversationId
    ]);

    // 3. Notify recipient
    $notifStmt = $pdo->prepare("
        INSERT INTO notifications (user_id, title, message, type)
        VALUES (:user_id, 'New Message', :msg, 'chat')
    ");
    $notifStmt->execute([
        'user_id' => $recipientId,
        'msg' => "{$currentUser['name']}: {$text}"
    ]);

    $pdo->commit();

    send_success('Message sent.', [
        'id' => (string)$messageId,
        'senderName' => $currentUser['name'],
        'text' => $text,
        'time' => date('g:i A', strtotime($now)),
        'isFromMe' => true,
        'isRead' => false
    ], 201);
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    send_error('Failed to send message.', 500);
}

<?php
// RentMate AI - Maintenance Request Detail & Timeline API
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

$code = isset($_GET['code']) ? trim($_GET['code']) : (isset($_GET['id']) ? trim($_GET['id']) : '');
if (empty($code)) {
    send_error('Request ID or code required.', 400);
}

$pdo = Database::getConnection();

$stmt = $pdo->prepare("
    SELECT m.*, t.name AS tenant_name, t.phone AS tenant_phone,
           ll.name AS landlord_name, ll.phone AS landlord_phone,
           p.title AS property_title, p.address AS property_address
    FROM maintenance_requests m
    INNER JOIN users t ON m.tenant_id = t.id
    INNER JOIN users ll ON m.landlord_id = ll.id
    INNER JOIN properties p ON m.property_id = p.id
    WHERE m.request_code = :code OR m.id = :id
    LIMIT 1
");
$stmt->execute(['code' => $code, 'id' => (int)$code]);
$req = $stmt->fetch();

if (!$req) {
    send_error('Maintenance request not found.', 404);
}

// Ownership check: must be landlord or tenant
if ($userId !== (int)$req['tenant_id'] && $userId !== (int)$req['landlord_id']) {
    send_error('Forbidden: You are not authorized to view this request.', 403);
}

// Fetch updates timeline
$timelineStmt = $pdo->prepare("
    SELECT u.status, u.update_note, u.created_at, usr.name AS updated_by
    FROM maintenance_updates u
    INNER JOIN users usr ON u.updated_by_user_id = usr.id
    WHERE u.request_id = :req_id
    ORDER BY u.created_at ASC
");
$timelineStmt->execute(['req_id' => $req['id']]);
$timeline = $timelineStmt->fetchAll();

send_success('Maintenance details retrieved.', [
    'request' => [
        'id' => $req['request_code'],
        'dbId' => (int)$req['id'],
        'title' => $req['title'],
        'category' => $req['category'],
        'date' => date('j F Y', strtotime($req['created_at'])),
        'priority' => $req['priority'],
        'status' => $req['status'],
        'description' => $req['description'],
        'note' => $req['note'] ?? '',
        'imagePath' => $req['image_path'] ?? '',
        'tenantName' => $req['tenant_name'],
        'landlordName' => $req['landlord_name'],
        'propertyTitle' => $req['property_title']
    ],
    'timeline' => $timeline
]);


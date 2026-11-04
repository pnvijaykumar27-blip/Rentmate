<?php
// RentMate AI - Maintenance Requests List API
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

$statusFilter = isset($_GET['status']) ? trim($_GET['status']) : '';
$pdo = Database::getConnection();

$where = [$isLandlord ? "m.landlord_id = :user_id" : "m.tenant_id = :user_id"];
$params = ['user_id' => $userId];

if (!empty($statusFilter)) {
    $where[] = "m.status = :status";
    $params['status'] = $statusFilter;
}

$whereClause = implode(" AND ", $where);

$sql = "
    SELECT m.id, m.request_code, m.title, m.category, m.description,
           m.priority, m.status, m.note, m.image_path, m.created_at,
           t.name AS tenant_name, p.title AS property_title
    FROM maintenance_requests m
    INNER JOIN users t ON m.tenant_id = t.id
    INNER JOIN properties p ON m.property_id = p.id
    WHERE {$whereClause}
    ORDER BY m.id DESC
";

$stmt = $pdo->prepare($sql);
$stmt->execute($params);
$rows = $stmt->fetchAll();

$formatted = array_map(function ($row) {
    return [
        'id' => $row['request_code'], // e.g. "RM-M1003"
        'dbId' => (int)$row['id'],
        'title' => $row['title'],
        'category' => $row['category'],
        'date' => date('j F Y', strtotime($row['created_at'])),
        'priority' => $row['priority'],
        'status' => $row['status'],
        'description' => $row['description'],
        'note' => $row['note'] ?? '',
        'imagePath' => $row['image_path'] ?? '',
        'tenantName' => $row['tenant_name'],
        'propertyTitle' => $row['property_title']
    ];
}, $rows);

send_success('Maintenance requests retrieved.', [
    'requests' => $formatted
]);


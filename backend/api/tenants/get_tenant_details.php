<?php
// RentMate AI - Get Tenant Details API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$landlordId = (int)$currentUser['id'];
$tenantId = (int)($_GET['tenant_id'] ?? 0);
$leaseId = (int)($_GET['lease_id'] ?? 0);

if ($tenantId <= 0 && $leaseId <= 0) {
    send_error('Tenant ID or Lease ID is required.', 422);
}

$pdo = Database::getConnection();

if ($leaseId > 0) {
    $stmt = $pdo->prepare("
        SELECT l.*, u.name, u.email, u.phone, u.profile_image,
               p.title AS property_title, p.address AS property_address, p.city AS property_city, p.unit_number,
               COALESCE(NULLIF(TRIM(p.landlord_name), ''), lu.name) AS landlord_name,
               COALESCE(NULLIF(TRIM(p.landlord_phone), ''), lu.phone) AS landlord_phone
        FROM leases l
        INNER JOIN users u ON l.tenant_id = u.id
        INNER JOIN properties p ON l.property_id = p.id
        INNER JOIN users lu ON l.landlord_id = lu.id
        WHERE l.id = :lid AND l.landlord_id = :landlord_id
        LIMIT 1
    ");
    $stmt->execute(['lid' => $leaseId, 'landlord_id' => $landlordId]);
} else {
    $stmt = $pdo->prepare("
        SELECT l.*, u.name, u.email, u.phone, u.profile_image,
               p.title AS property_title, p.address AS property_address, p.city AS property_city, p.unit_number,
               COALESCE(NULLIF(TRIM(p.landlord_name), ''), lu.name) AS landlord_name,
               COALESCE(NULLIF(TRIM(p.landlord_phone), ''), lu.phone) AS landlord_phone
        FROM leases l
        INNER JOIN users u ON l.tenant_id = u.id
        INNER JOIN properties p ON l.property_id = p.id
        INNER JOIN users lu ON l.landlord_id = lu.id
        WHERE l.tenant_id = :tid AND l.landlord_id = :landlord_id
        ORDER BY l.id DESC
        LIMIT 1
    ");
    $stmt->execute(['tid' => $tenantId, 'landlord_id' => $landlordId]);
}

$row = $stmt->fetch();
if (!$row) {
    send_error('Tenant details not found.', 404);
}

$tid = (int)$row['tenant_id'];
$lid = (int)$row['id'];
$pid = (int)$row['property_id'];

// Payment history
$pmtStmt = $pdo->prepare("
    SELECT id, amount, due_date, paid_date, payment_status, payment_method, transaction_ref
    FROM payments
    WHERE lease_id = :lid AND tenant_id = :tid
    ORDER BY due_date DESC, id DESC
    LIMIT 24
");
$pmtStmt->execute(['lid' => $lid, 'tid' => $tid]);
$payments = array_map(function ($p) {
    return [
        'id' => (string)$p['id'],
        'amount' => (float)$p['amount'],
        'dueDate' => $p['due_date'],
        'paidDate' => $p['paid_date'] ?? '',
        'status' => $p['payment_status'],
        'method' => $p['payment_method'] ?? ''
    ];
}, $pmtStmt->fetchAll());

// Maintenance requests
$mntStmt = $pdo->prepare("
    SELECT id, title, description, status, priority, created_at
    FROM maintenance_requests
    WHERE property_id = :pid AND tenant_id = :tid
    ORDER BY created_at DESC
    LIMIT 20
");
$mntStmt->execute(['pid' => $pid, 'tid' => $tid]);
$maintenance = array_map(function ($m) {
    return [
        'id' => (string)$m['id'],
        'title' => $m['title'],
        'description' => $m['description'] ?? '',
        'status' => $m['status'],
        'priority' => $m['priority'] ?? 'Medium',
        'createdAt' => date('d M Y', strtotime($m['created_at']))
    ];
}, $mntStmt->fetchAll());

send_success('Tenant details retrieved.', [
    'id' => (string)$tid,
    'leaseId' => (string)$lid,
    'name' => $row['name'],
    'email' => $row['email'],
    'phone' => $row['phone'] ?? '',
    'profileImage' => $row['profile_image'] ?? '',
    'propertyId' => (string)$pid,
    'propertyName' => $row['property_title'],
    'propertyAddress' => $row['property_address'],
    'propertyCity' => $row['property_city'],
    'unitNumber' => $row['unit_number'] ?? '',
    'landlordName' => $row['landlord_name'] ?? '',
    'landlordPhone' => $row['landlord_phone'] ?? '',
    'monthlyRent' => (float)$row['rent_amount'],
    'depositAmount' => (float)$row['deposit_amount'],
    'joiningDate' => date('d M Y', strtotime($row['start_date'])),
    'leaseEnds' => date('d M Y', strtotime($row['end_date'])),
    'agreementStatus' => $row['agreement_status'],
    'payments' => $payments,
    'maintenanceRequests' => $maintenance
]);

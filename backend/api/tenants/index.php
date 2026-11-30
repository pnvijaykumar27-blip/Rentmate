<?php
// RentMate AI - Landlord Tenants List API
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
$search = trim((string)($_GET['search'] ?? ''));
$statusFilter = trim((string)($_GET['status'] ?? ''));

$pdo = Database::getConnection();

$sql = "
    SELECT u.id, u.name, u.phone, u.email, u.profile_image,
           l.id AS lease_id, l.property_id, l.start_date, l.end_date,
           l.rent_amount, l.deposit_amount, l.agreement_status,
           p.title AS property_name, p.unit_number,
           (
               SELECT pmt.payment_status 
               FROM payments pmt 
               WHERE pmt.tenant_id = u.id AND pmt.lease_id = l.id 
               ORDER BY pmt.due_date DESC, pmt.id DESC
               LIMIT 1
           ) AS latest_payment_status
    FROM leases l
    INNER JOIN users u ON l.tenant_id = u.id
    INNER JOIN properties p ON l.property_id = p.id
    WHERE l.landlord_id = :landlord_id
      AND l.agreement_status IN ('Active', 'Pending')
";

$params = ['landlord_id' => $landlordId];

if ($search !== '') {
    $sql .= " AND (u.name LIKE :search OR u.phone LIKE :search OR u.email LIKE :search OR p.title LIKE :search)";
    $params['search'] = '%' . $search . '%';
}

$sql .= " ORDER BY l.id DESC";

$stmt = $pdo->prepare($sql);
$stmt->execute($params);
$rows = $stmt->fetchAll();

$paidCount = 0;
$pendingCount = 0;
$overdueCount = 0;
$formatted = [];

foreach ($rows as $row) {
    $words = explode(' ', trim((string)$row['name']));
    $initials = '';
    foreach (array_slice($words, 0, 2) as $w) {
        $initials .= strtoupper(substr($w, 0, 1));
    }
    if (empty($initials)) {
        $initials = 'TN';
    }

    $rawStatus = $row['latest_payment_status'] ?? 'Pending';
    if (strcasecmp($rawStatus, 'Overdue') === 0) {
        $status = 'Overdue';
        $overdueCount++;
    } elseif (strcasecmp($rawStatus, 'Paid') === 0) {
        $status = 'Paid';
        $paidCount++;
    } else {
        $status = 'Pending';
        $pendingCount++;
    }

    if ($statusFilter !== '' && strcasecmp($statusFilter, 'All') !== 0 && strcasecmp($statusFilter, $status) !== 0) {
        continue;
    }

    $unit = !empty($row['unit_number']) ? $row['unit_number'] : 'Unit';
    $propDetails = "{$row['property_name']} · {$unit}";
    $leaseEndsFormatted = !empty($row['end_date']) ? date('d M Y', strtotime($row['end_date'])) : '';
    $joiningFormatted = !empty($row['start_date']) ? date('d M Y', strtotime($row['start_date'])) : '';

    $formatted[] = [
        'id' => (string)$row['id'],
        'leaseId' => (string)$row['lease_id'],
        'initials' => $initials,
        'name' => $row['name'],
        'propertyId' => (string)$row['property_id'],
        'propertyName' => $row['property_name'],
        'unitNumber' => $unit,
        'propertyDetails' => $propDetails,
        'phone' => $row['phone'] ?? '',
        'email' => $row['email'] ?? '',
        'profileImage' => $row['profile_image'] ?? '',
        'monthlyRent' => (float)$row['rent_amount'],
        'depositAmount' => (float)$row['deposit_amount'],
        'joiningDate' => $joiningFormatted,
        'leaseEnds' => $leaseEndsFormatted,
        'status' => $status,
        'agreementStatus' => $row['agreement_status']
    ];
}

send_success('Tenants retrieved.', [
    'summary' => [
        'totalActive' => count($rows),
        'paidCount' => $paidCount,
        'pendingCount' => $pendingCount,
        'overdueCount' => $overdueCount
    ],
    'tenants' => $formatted
]);

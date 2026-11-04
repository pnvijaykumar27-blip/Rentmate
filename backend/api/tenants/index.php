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
$pdo = Database::getConnection();

$stmt = $pdo->prepare("
    SELECT u.id, u.name, u.phone, u.email,
           p.title AS property_name, p.unit_number,
           l.end_date, l.agreement_status,
           (
               SELECT pmt.payment_status 
               FROM payments pmt 
               WHERE pmt.tenant_id = u.id AND pmt.lease_id = l.id 
               ORDER BY pmt.due_date DESC 
               LIMIT 1
           ) AS latest_payment_status
    FROM leases l
    INNER JOIN users u ON l.tenant_id = u.id
    INNER JOIN properties p ON l.property_id = p.id
    WHERE l.landlord_id = :landlord_id
    ORDER BY l.id ASC
");
$stmt->execute(['landlord_id' => $landlordId]);
$rows = $stmt->fetchAll();

$formatted = array_map(function ($row) {
    // Generate initials (e.g. "Aarav Shah" -> "AS")
    $words = explode(' ', trim($row['name']));
    $initials = '';
    foreach (array_slice($words, 0, 2) as $w) {
        $initials .= strtoupper(substr($w, 0, 1));
    }
    if (empty($initials)) {
        $initials = 'TN';
    }

    $status = ($row['latest_payment_status'] === 'Overdue') ? 'Overdue' : 'Paid';
    $unit = !empty($row['unit_number']) ? $row['unit_number'] : 'Unit';
    $propDetails = "{$row['property_name']} · {$unit}";
    $leaseEndsFormatted = !empty($row['end_date']) ? date('d F Y', strtotime($row['end_date'])) : '';

    return [
        'id' => (string)$row['id'],
        'initials' => $initials,
        'name' => $row['name'],
        'propertyDetails' => $propDetails,
        'phone' => $row['phone'],
        'status' => $status,
        'leaseEnds' => $leaseEndsFormatted,
        'email' => $row['email']
    ];
}, $rows);

send_success('Tenants retrieved.', [
    'tenants' => $formatted
]);


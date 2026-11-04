<?php
// RentMate AI - Payments List API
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

$where = [$isLandlord ? "pmt.landlord_id = :user_id" : "pmt.tenant_id = :user_id"];
$params = ['user_id' => $userId];

if (!empty($statusFilter) && in_array(strtolower($statusFilter), ['paid', 'pending', 'overdue'], true)) {
    $where[] = "LOWER(pmt.payment_status) = :status";
    $params['status'] = strtolower($statusFilter);
}

$whereClause = implode(" AND ", $where);

$sql = "
    SELECT pmt.id, pmt.amount, pmt.payment_method, pmt.transaction_reference,
           pmt.payment_status, pmt.due_date, pmt.paid_at,
           t.name AS tenant_name,
           p.title AS property_title, p.unit_number
    FROM payments pmt
    INNER JOIN users t ON pmt.tenant_id = t.id
    INNER JOIN leases l ON pmt.lease_id = l.id
    INNER JOIN properties p ON l.property_id = p.id
    WHERE {$whereClause}
    ORDER BY pmt.due_date DESC, pmt.id DESC
";

$stmt = $pdo->prepare($sql);
$stmt->execute($params);
$rows = $stmt->fetchAll();

$formatted = array_map(function ($row) {
    $unit = !empty($row['unit_number']) ? $row['unit_number'] : 'Unit';
    $propDetails = "{$row['property_title']} · {$unit}";
    $method = $row['payment_method'] ?? 'UPI';

    if ($row['payment_status'] === 'Paid' && !empty($row['paid_at'])) {
        $dateOrDue = "Paid " . date('j F Y', strtotime($row['paid_at'])) . " · " . $method;
    } else {
        $dateOrDue = "Due " . date('j F Y', strtotime($row['due_date']));
    }

    return [
        'id' => (string)$row['id'],
        'tenantName' => $row['tenant_name'],
        'propertyDetails' => $propDetails,
        'amount' => '₹' . number_format((float)$row['amount']),
        'rawAmount' => (float)$row['amount'],
        'status' => $row['payment_status'],
        'dateOrDue' => $dateOrDue,
        'paymentMethod' => $method,
        'transactionReference' => $row['transaction_reference'] ?? ''
    ];
}, $rows);

send_success('Payments retrieved.', [
    'payments' => $formatted
]);


<?php
// RentMate AI - Landlord Rent Collection Analytics Summary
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
    SELECT 
        COALESCE(SUM(CASE WHEN payment_status = 'Paid' THEN amount ELSE 0 END), 0) AS total_collected,
        COALESCE(SUM(CASE WHEN payment_status = 'Pending' THEN amount ELSE 0 END), 0) AS total_pending,
        COALESCE(SUM(CASE WHEN payment_status = 'Overdue' THEN amount ELSE 0 END), 0) AS total_overdue,
        COUNT(CASE WHEN payment_status = 'Paid' THEN 1 END) AS count_paid,
        COUNT(CASE WHEN payment_status = 'Pending' THEN 1 END) AS count_pending,
        COUNT(CASE WHEN payment_status = 'Overdue' THEN 1 END) AS count_overdue
    FROM payments
    WHERE landlord_id = :landlord_id
");
$stmt->execute(['landlord_id' => $landlordId]);
$data = $stmt->fetch();

$totalDue = (float)$data['total_collected'] + (float)$data['total_pending'] + (float)$data['total_overdue'];
$progressPct = ($totalDue > 0) ? round(((float)$data['total_collected'] / $totalDue) * 100) : 100;

send_success('Rent collection summary retrieved.', [
    'totalCollected' => '₹' . number_format((float)$data['total_collected']),
    'totalPending' => '₹' . number_format((float)$data['total_pending']),
    'totalOverdue' => '₹' . number_format((float)$data['total_overdue']),
    'rawCollected' => (float)$data['total_collected'],
    'rawPending' => (float)$data['total_pending'],
    'rawOverdue' => (float)$data['total_overdue'],
    'countPaid' => (int)$data['count_paid'],
    'countPending' => (int)$data['count_pending'],
    'countOverdue' => (int)$data['count_overdue'],
    'collectionPercentage' => $progressPct
]);


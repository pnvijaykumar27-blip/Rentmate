<?php
// RentMate AI - Digital Rent Receipt Details API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];

$paymentId = isset($_GET['payment_id']) ? (int)$_GET['payment_id'] : 0;
$receiptNumber = isset($_GET['receipt_number']) ? trim($_GET['receipt_number']) : '';

$pdo = Database::getConnection();

$sql = "
    SELECT r.*, pmt.tenant_id, pmt.landlord_id
    FROM rent_receipts r
    INNER JOIN payments pmt ON r.payment_id = pmt.id
    WHERE " . ($paymentId > 0 ? "r.payment_id = :payment_id" : "r.receipt_number = :receipt_number") . "
    LIMIT 1
";

$stmt = $pdo->prepare($sql);
if ($paymentId > 0) {
    $stmt->execute(['payment_id' => $paymentId]);
} else {
    $stmt->execute(['receipt_number' => $receiptNumber]);
}

$receipt = $stmt->fetch();

if (!$receipt) {
    // If no specific receipt exists yet, look up latest receipt for current user
    $fallbackStmt = $pdo->prepare("
        SELECT r.*, pmt.tenant_id, pmt.landlord_id
        FROM rent_receipts r
        INNER JOIN payments pmt ON r.payment_id = pmt.id
        WHERE pmt.tenant_id = :uid OR pmt.landlord_id = :uid
        ORDER BY r.id DESC
        LIMIT 1
    ");
    $fallbackStmt->execute(['uid' => $userId]);
    $receipt = $fallbackStmt->fetch();
}

if (!$receipt) {
    send_error('Receipt not found.', 404);
}

// Ownership check: User must be tenant or landlord
if ($userId !== (int)$receipt['tenant_id'] && $userId !== (int)$receipt['landlord_id']) {
    send_error('Forbidden: You are not authorized to view this receipt.', 403);
}

send_success('Receipt retrieved.', [
    'receipt' => [
        'id' => (string)$receipt['id'],
        'receiptNumber' => $receipt['receipt_number'],
        'issueDate' => date('d F Y', strtotime($receipt['issue_date'])),
        'tenantName' => $receipt['tenant_name'],
        'landlordName' => $receipt['landlord_name'],
        'propertyDetails' => $receipt['property_details'],
        'amount' => '₹' . number_format((float)$receipt['amount']),
        'rawAmount' => (float)$receipt['amount'],
        'paymentMethod' => $receipt['payment_method'],
        'transactionId' => $receipt['transaction_id'],
        'notes' => $receipt['notes']
    ]
]);


<?php
// RentMate AI - Initiate Rent Payment API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['tenant'], $currentUser);

$input = get_request_data();
$paymentId = isset($input['payment_id']) ? (int)$input['payment_id'] : 0;
$method = trim($input['method'] ?? 'UPI');

$pdo = Database::getConnection();

// Find payment record or get the tenant's next pending payment
if ($paymentId > 0) {
    $stmt = $pdo->prepare("
        SELECT pmt.*, p.title AS property_title, u.name AS landlord_name
        FROM payments pmt
        INNER JOIN leases l ON pmt.lease_id = l.id
        INNER JOIN properties p ON l.property_id = p.id
        INNER JOIN users u ON pmt.landlord_id = u.id
        WHERE pmt.id = :id AND pmt.tenant_id = :tenant_id
        LIMIT 1
    ");
    $stmt->execute(['id' => $paymentId, 'tenant_id' => $currentUser['id']]);
} else {
    // Look up most urgent pending or overdue payment for this tenant
    $stmt = $pdo->prepare("
        SELECT pmt.*, p.title AS property_title, u.name AS landlord_name
        FROM payments pmt
        INNER JOIN leases l ON pmt.lease_id = l.id
        INNER JOIN properties p ON l.property_id = p.id
        INNER JOIN users u ON pmt.landlord_id = u.id
        WHERE pmt.tenant_id = :tenant_id AND pmt.payment_status IN ('Pending', 'Overdue')
        ORDER BY pmt.due_date ASC
        LIMIT 1
    ");
    $stmt->execute(['tenant_id' => $currentUser['id']]);
}

$payment = $stmt->fetch();

if (!$payment) {
    send_error('No pending rent payment found.', 404);
}

if ($payment['payment_status'] === 'Paid') {
    send_error('This rent payment has already been completed.', 400);
}

// Generate an order reference (Razorpay test mode compatible or test intent)
$orderId = 'order_' . bin2hex(random_bytes(8));
$amountInPaise = (int)($payment['amount'] * 100);

send_success('Payment initiated.', [
    'paymentId' => (int)$payment['id'],
    'orderId' => $orderId,
    'amount' => (float)$payment['amount'],
    'formattedAmount' => '₹' . number_format((float)$payment['amount']),
    'currency' => 'INR',
    'propertyTitle' => $payment['property_title'],
    'landlordName' => $payment['landlord_name'],
    'paymentMethod' => $method,
    'mode' => 'sandbox_verified'
]);


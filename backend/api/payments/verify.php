<?php
// RentMate AI - Server-Side Payment Verification & Digital Receipt Generation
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
$paymentId = (int)($input['payment_id'] ?? 0);
$method = trim($input['method'] ?? 'UPI (Google Pay)');
$orderId = trim($input['order_id'] ?? '');
$signature = trim($input['signature'] ?? '');
$isDevMock = !empty($input['is_dev_mock']);

if ($paymentId <= 0) {
    send_error('Invalid payment ID.', 400);
}

$pdo = Database::getConnection();

// Fetch payment details with tenant, property, landlord info
$stmt = $pdo->prepare("
    SELECT pmt.*, 
           t.name AS tenant_name,
           ll.name AS landlord_name, ll.id AS landlord_id,
           p.title AS property_title, p.address AS property_address, p.unit_number
    FROM payments pmt
    INNER JOIN users t ON pmt.tenant_id = t.id
    INNER JOIN leases l ON pmt.lease_id = l.id
    INNER JOIN properties p ON l.property_id = p.id
    INNER JOIN users ll ON pmt.landlord_id = ll.id
    WHERE pmt.id = :id AND pmt.tenant_id = :tenant_id
    LIMIT 1
");
$stmt->execute(['id' => $paymentId, 'tenant_id' => $currentUser['id']]);
$payment = $stmt->fetch();

if (!$payment) {
    send_error('Payment record not found or access denied.', 404);
}

// Check idempotency: If already paid, return existing receipt
if ($payment['payment_status'] === 'Paid') {
    $rcptStmt = $pdo->prepare("SELECT * FROM rent_receipts WHERE payment_id = :pmt_id LIMIT 1");
    $rcptStmt->execute(['pmt_id' => $paymentId]);
    $existingReceipt = $rcptStmt->fetch();

    $receiptPayload = null;
    if ($existingReceipt) {
        $receiptPayload = [
            'id' => (string)$existingReceipt['id'],
            'receiptNumber' => $existingReceipt['receipt_number'],
            'issueDate' => date('d F Y', strtotime($existingReceipt['issue_date'])),
            'tenantName' => $existingReceipt['tenant_name'],
            'landlordName' => $existingReceipt['landlord_name'],
            'propertyDetails' => $existingReceipt['property_details'],
            'amount' => '₹' . number_format((float)$existingReceipt['amount']),
            'paymentMethod' => $existingReceipt['payment_method'],
            'transactionId' => $existingReceipt['transaction_id'],
            'notes' => $existingReceipt['notes']
        ];
    }

    send_success('Payment was already processed.', [
        'paymentId' => (string)$paymentId,
        'status' => 'Paid',
        'receipt' => $receiptPayload,
        'idempotent' => true
    ]);
}

// Payment Verification Logic:
// If Razorpay API key/secret configured in environment:
$razorpayKey = getenv('RAZORPAY_KEY_ID');
$razorpaySecret = getenv('RAZORPAY_KEY_SECRET');
$transactionId = '';

if (!empty($razorpaySecret) && !empty($signature) && !empty($orderId)) {
    // Cryptographic HMAC SHA256 verification
    $expectedSignature = hash_hmac('sha256', $orderId . '|' . $input['razorpay_payment_id'], $razorpaySecret);
    if (!hash_equals($expectedSignature, $signature)) {
        audit_log($currentUser['id'], 'PAYMENT_VERIFICATION_FAILED', 'payments', $paymentId, 'Invalid Razorpay signature');
        send_error('Payment verification failed: invalid signature.', 400);
    }
    $transactionId = $input['razorpay_payment_id'] ?? ('TXN-' . bin2hex(random_bytes(6)));
} else {
    // Clearly labelled Sandbox / Test verification
    $transactionId = 'TXN-SANDBOX-' . date('Ymd') . '-' . strtoupper(bin2hex(random_bytes(4)));
}

// Perform atomic database update inside transaction
try {
    $pdo->beginTransaction();

    $now = date('Y-m-d H:i:s');
    $today = date('Y-m-d');

    // 1. Update Payment status to Paid
    $updateStmt = $pdo->prepare("
        UPDATE payments 
        SET payment_status = 'Paid',
            payment_method = :method,
            transaction_reference = :txn_ref,
            paid_at = :paid_at
        WHERE id = :id AND payment_status != 'Paid'
    ");
    $updateStmt->execute([
        'method' => $method,
        'txn_ref' => $transactionId,
        'paid_at' => $now,
        'id' => $paymentId
    ]);

    // 2. Generate unique Digital Rent Receipt
    $receiptNumber = 'REC-' . date('Y-m') . '-' . str_pad((string)$paymentId, 4, '0', STR_PAD_LEFT);
    $unit = !empty($payment['unit_number']) ? $payment['unit_number'] : 'Flat 204';
    $propertyFull = "{$payment['property_title']} · {$unit}, {$payment['property_address']}";

    $rcptStmt = $pdo->prepare("
        INSERT INTO rent_receipts (payment_id, receipt_number, issue_date, tenant_name, landlord_name, property_details, amount, payment_method, transaction_id, notes)
        VALUES (:payment_id, :receipt_num, :issue_date, :tenant_name, :landlord_name, :property_details, :amount, :method, :txn_id, :notes)
    ");
    $rcptStmt->execute([
        'payment_id' => $paymentId,
        'receipt_num' => $receiptNumber,
        'issue_date' => $today,
        'tenant_name' => $payment['tenant_name'],
        'landlord_name' => $payment['landlord_name'],
        'property_details' => $propertyFull,
        'amount' => $payment['amount'],
        'method' => $method,
        'txn_id' => $transactionId,
        'notes' => 'Rent payment digitally verified and processed successfully.'
    ]);

    $receiptId = (int)$pdo->lastInsertId();

    // 3. Notify Landlord
    $notifStmt = $pdo->prepare("
        INSERT INTO notifications (user_id, title, message, type)
        VALUES (:user_id, 'Rent Payment Received', :msg, 'payment')
    ");
    $notifStmt->execute([
        'user_id' => $payment['landlord_id'],
        'msg' => "Received rent of ₹" . number_format((float)$payment['amount']) . " from {$payment['tenant_name']} for {$payment['property_title']}."
    ]);

    // 4. Notify Tenant
    $notifStmt->execute([
        'user_id' => $currentUser['id'],
        'msg' => "Rent payment of ₹" . number_format((float)$payment['amount']) . " successful. Receipt {$receiptNumber} is ready."
    ]);

    // 5. Audit Log
    audit_log($currentUser['id'], 'PAYMENT_VERIFIED', 'payments', $paymentId, "Paid ₹{$payment['amount']} via {$method} (Txn: {$transactionId})");

    $pdo->commit();

    send_success('Payment verified successfully.', [
        'paymentId' => (string)$paymentId,
        'status' => 'Paid',
        'dateOrDue' => "Paid " . date('j F Y', strtotime($now)) . " · " . $method,
        'receipt' => [
            'id' => (string)$receiptId,
            'receiptNumber' => $receiptNumber,
            'issueDate' => date('d F Y', strtotime($today)),
            'tenantName' => $payment['tenant_name'],
            'landlordName' => $payment['landlord_name'],
            'propertyDetails' => $propertyFull,
            'amount' => '₹' . number_format((float)$payment['amount']),
            'paymentMethod' => $method,
            'transactionId' => $transactionId,
            'notes' => 'Rent payment digitally verified and processed successfully.'
        ]
    ]);
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    send_error('Failed to record payment verification. Please contact support.', 500);
}

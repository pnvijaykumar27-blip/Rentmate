<?php
// RentMate AI - Assign Tenant via Invitation Code API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['tenant'], $currentUser);

$tenantId = (int)$currentUser['id'];
$input = json_decode(file_get_contents('php://input'), true) ?: $_POST;

$code = strtoupper(trim((string)($input['invitation_code'] ?? ($input['code'] ?? ''))));
$moveInDate = trim((string)($input['move_in_date'] ?? date('Y-m-d')));

if ($code === '') {
    send_error('Invitation code is required.', 422);
}

$parsedDate = date_create($moveInDate) ?: new DateTime();
$startDateSql = $parsedDate->format('Y-m-d');
$endDateSql = (clone $parsedDate)->modify('+11 months')->format('Y-m-d');

$pdo = Database::getConnection();

try {
    $stmt = $pdo->prepare("SELECT * FROM property_invitations WHERE invitation_code = :code LIMIT 1");
    $stmt->execute(['code' => $code]);
    $inv = $stmt->fetch();

    if (!$inv) {
        send_error('Invalid invitation code.', 404);
    }
    if ($inv['status'] !== 'Active') {
        send_error('This invitation code has already been used or revoked.', 409);
    }
    if (strtotime($inv['expires_at']) < time()) {
        $pdo->prepare("UPDATE property_invitations SET status = 'Expired' WHERE id = :id")->execute(['id' => $inv['id']]);
        send_error('This invitation code has expired.', 410);
    }

    $propertyId = (int)$inv['property_id'];
    $landlordId = (int)$inv['landlord_id'];

    $activeStmt = $pdo->prepare("SELECT id FROM leases WHERE property_id = :pid AND agreement_status = 'Active' LIMIT 1");
    $activeStmt->execute(['pid' => $propertyId]);
    if ($activeStmt->fetch()) {
        send_error('This property already has an active tenant.', 409);
    }

    $pdo->beginTransaction();

    $leaseStmt = $pdo->prepare("
        INSERT INTO leases (property_id, tenant_id, landlord_id, start_date, end_date, rent_amount, deposit_amount, agreement_status)
        VALUES (:pid, :tid, :lid, :start_date, :end_date, :rent, :deposit, 'Active')
    ");
    $leaseStmt->execute([
        'pid' => $propertyId,
        'tid' => $tenantId,
        'lid' => $landlordId,
        'start_date' => $startDateSql,
        'end_date' => $endDateSql,
        'rent' => (float)$inv['monthly_rent'],
        'deposit' => (float)$inv['deposit_amount']
    ]);
    $leaseId = (int)$pdo->lastInsertId();

    $pdo->prepare("UPDATE property_invitations SET status = 'Used', used_by_tenant_id = :tid WHERE id = :id")
        ->execute(['tid' => $tenantId, 'id' => (int)$inv['id']]);

    $pdo->prepare("UPDATE properties SET status = 'Occupied' WHERE id = :pid")
        ->execute(['pid' => $propertyId]);

    $dueDate = $parsedDate->format('Y-m-05');
    $pdo->prepare("
        INSERT INTO payments (lease_id, tenant_id, landlord_id, amount, due_date, payment_status)
        VALUES (:lease_id, :tid, :lid, :amount, :due_date, 'Pending')
    ")->execute([
        'lease_id' => $leaseId,
        'tid' => $tenantId,
        'lid' => $landlordId,
        'amount' => (float)$inv['monthly_rent'],
        'due_date' => $dueDate
    ]);

    $pdo->commit();

    send_success('Successfully linked to property!', [
        'leaseId' => (string)$leaseId,
        'propertyId' => (string)$propertyId
    ], 201);
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    send_error('Failed to assign tenant: ' . $e->getMessage(), 500);
}

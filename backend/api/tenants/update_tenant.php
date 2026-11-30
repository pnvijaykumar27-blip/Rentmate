<?php
// RentMate AI - Update Tenant & Lease Details API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST' && $_SERVER['REQUEST_METHOD'] !== 'PUT') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$landlordId = (int)$currentUser['id'];
$input = json_decode(file_get_contents('php://input'), true) ?: $_POST;

$leaseId = (int)($input['lease_id'] ?? 0);
$tenantId = (int)($input['tenant_id'] ?? 0);
$name = trim((string)($input['name'] ?? ''));
$phone = trim((string)($input['phone'] ?? ''));
$email = trim((string)($input['email'] ?? ''));
$monthlyRent = isset($input['monthly_rent']) ? (float)$input['monthly_rent'] : null;
$securityDeposit = isset($input['security_deposit']) ? (float)$input['security_deposit'] : null;

if ($leaseId <= 0 && $tenantId <= 0) {
    send_error('Lease ID or Tenant ID is required.', 422);
}

$pdo = Database::getConnection();

if ($leaseId > 0) {
    $stmt = $pdo->prepare("SELECT * FROM leases WHERE id = :lid AND landlord_id = :landlord_id LIMIT 1");
    $stmt->execute(['lid' => $leaseId, 'landlord_id' => $landlordId]);
} else {
    $stmt = $pdo->prepare("SELECT * FROM leases WHERE tenant_id = :tid AND landlord_id = :landlord_id AND agreement_status IN ('Active', 'Pending') ORDER BY id DESC LIMIT 1");
    $stmt->execute(['tid' => $tenantId, 'landlord_id' => $landlordId]);
}

$lease = $stmt->fetch();
if (!$lease) {
    send_error('Tenant lease not found or unauthorized.', 404);
}

$targetTenantId = (int)$lease['tenant_id'];
$targetLeaseId = (int)$lease['id'];

if ($phone !== '') {
    $digits = preg_replace('/\D/', '', $phone);
    if (strlen($digits) < 10 || strlen($digits) > 13) {
        send_error('Valid phone number (10 digits) is required.', 422);
    }
}

if ($email !== '' && !filter_var($email, FILTER_VALIDATE_EMAIL)) {
    send_error('Valid email address is required.', 422);
}

if ($monthlyRent !== null && $monthlyRent <= 0) {
    send_error('Monthly rent must be greater than 0.', 422);
}

try {
    $pdo->beginTransaction();

    $userUpdates = [];
    $userParams = ['id' => $targetTenantId];
    if ($name !== '') {
        $userUpdates[] = "name = :name";
        $userParams['name'] = $name;
    }
    if ($phone !== '') {
        $userUpdates[] = "phone = :phone";
        $userParams['phone'] = $phone;
    }
    if ($email !== '') {
        $userUpdates[] = "email = :email";
        $userParams['email'] = $email;
    }

    if (!empty($userUpdates)) {
        $sql = "UPDATE users SET " . implode(', ', $userUpdates) . " WHERE id = :id";
        $pdo->prepare($sql)->execute($userParams);
    }

    $leaseUpdates = [];
    $leaseParams = ['id' => $targetLeaseId];
    if ($monthlyRent !== null) {
        $leaseUpdates[] = "rent_amount = :rent";
        $leaseParams['rent'] = $monthlyRent;
    }
    if ($securityDeposit !== null && $securityDeposit >= 0) {
        $leaseUpdates[] = "deposit_amount = :deposit";
        $leaseParams['deposit'] = $securityDeposit;
    }

    if (!empty($leaseUpdates)) {
        $sql = "UPDATE leases SET " . implode(', ', $leaseUpdates) . " WHERE id = :id";
        $pdo->prepare($sql)->execute($leaseParams);
    }

    $pdo->commit();
    send_success('Tenant details updated successfully.');
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    send_error('Failed to update tenant: ' . $e->getMessage(), 500);
}

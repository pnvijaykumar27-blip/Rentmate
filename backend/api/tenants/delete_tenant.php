<?php
// RentMate AI - Remove Tenant Assignment API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST' && $_SERVER['REQUEST_METHOD'] !== 'DELETE') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$landlordId = (int)$currentUser['id'];
$input = json_decode(file_get_contents('php://input'), true) ?: $_POST;

$leaseId = (int)($input['lease_id'] ?? ($_GET['lease_id'] ?? 0));
$tenantId = (int)($input['tenant_id'] ?? ($_GET['tenant_id'] ?? 0));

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

try {
    $pdo->beginTransaction();

    $updLease = $pdo->prepare("UPDATE leases SET agreement_status = 'Terminated' WHERE id = :id");
    $updLease->execute(['id' => (int)$lease['id']]);

    $updProp = $pdo->prepare("UPDATE properties SET status = 'Vacant' WHERE id = :pid");
    $updProp->execute(['pid' => (int)$lease['property_id']]);

    $pdo->commit();
    send_success('Tenant assignment removed and property marked as Vacant.');
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    send_error('Failed to remove tenant assignment: ' . $e->getMessage(), 500);
}

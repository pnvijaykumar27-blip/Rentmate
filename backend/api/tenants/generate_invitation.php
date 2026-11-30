<?php
// RentMate AI - Generate Property Invitation Code API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$landlordId = (int)$currentUser['id'];
$input = json_decode(file_get_contents('php://input'), true) ?: $_POST;

$propertyId = (int)($input['property_id'] ?? 0);
if ($propertyId <= 0) {
    send_error('Valid property ID is required.', 422);
}

$pdo = Database::getConnection();

$propStmt = $pdo->prepare("SELECT id, title, rent_amount, deposit_amount FROM properties WHERE id = :pid AND landlord_id = :lid LIMIT 1");
$propStmt->execute(['pid' => $propertyId, 'lid' => $landlordId]);
$property = $propStmt->fetch();

if (!$property) {
    send_error('Property not found or unauthorized.', 404);
}

$activeStmt = $pdo->prepare("SELECT id FROM leases WHERE property_id = :pid AND agreement_status = 'Active' LIMIT 1");
$activeStmt->execute(['pid' => $propertyId]);
if ($activeStmt->fetch()) {
    send_error('This property already has an active tenant.', 409);
}

$monthlyRent = isset($input['monthly_rent']) ? (float)$input['monthly_rent'] : (float)$property['rent_amount'];
$depositAmount = isset($input['deposit_amount']) ? (float)$input['deposit_amount'] : (float)$property['deposit_amount'];

// Revoke any previous active codes for this property
$pdo->prepare("UPDATE property_invitations SET status = 'Revoked' WHERE property_id = :pid AND status = 'Active'")->execute(['pid' => $propertyId]);

$code = 'RM-' . strtoupper(substr(bin2hex(random_bytes(4)), 0, 6));
$expiresAt = date('Y-m-d H:i:s', strtotime('+7 days'));

$ins = $pdo->prepare("
    INSERT INTO property_invitations (landlord_id, property_id, invitation_code, monthly_rent, deposit_amount, status, expires_at)
    VALUES (:lid, :pid, :code, :rent, :deposit, 'Active', :exp)
");
$ins->execute([
    'lid' => $landlordId,
    'pid' => $propertyId,
    'code' => $code,
    'rent' => $monthlyRent,
    'deposit' => $depositAmount,
    'exp' => $expiresAt
]);

send_success('Invitation code generated.', [
    'invitationCode' => $code,
    'propertyId' => (string)$propertyId,
    'propertyTitle' => $property['title'],
    'monthlyRent' => $monthlyRent,
    'depositAmount' => $depositAmount,
    'expiresAt' => date('d M Y', strtotime($expiresAt))
], 201);

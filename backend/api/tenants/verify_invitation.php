<?php
// RentMate AI - Verify Property Invitation Code API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET' && $_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$input = json_decode(file_get_contents('php://input'), true) ?: $_REQUEST;
$code = strtoupper(trim((string)($input['code'] ?? ($input['invitation_code'] ?? ''))));

if ($code === '') {
    send_error('Invitation code is required.', 422);
}

$pdo = Database::getConnection();

$stmt = $pdo->prepare("
    SELECT i.*, p.title AS property_title, p.address AS property_address, p.city AS property_city,
           u.name AS landlord_name
    FROM property_invitations i
    INNER JOIN properties p ON i.property_id = p.id
    INNER JOIN users u ON i.landlord_id = u.id
    WHERE i.invitation_code = :code
    LIMIT 1
");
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

send_success('Invitation code is valid.', [
    'valid' => true,
    'invitationCode' => $inv['invitation_code'],
    'propertyId' => (string)$inv['property_id'],
    'propertyTitle' => $inv['property_title'],
    'propertyAddress' => $inv['property_address'],
    'propertyCity' => $inv['property_city'],
    'landlordId' => (string)$inv['landlord_id'],
    'landlordName' => $inv['landlord_name'],
    'monthlyRent' => (float)$inv['monthly_rent'],
    'depositAmount' => (float)$inv['deposit_amount']
]);

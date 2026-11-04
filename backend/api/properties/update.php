<?php
// RentMate AI - Update Property API (Landlord Ownership Enforced)
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST' && $_SERVER['REQUEST_METHOD'] !== 'PUT') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$input = get_request_data();
$id = (int)($input['id'] ?? ($_GET['id'] ?? 0));
if ($id <= 0) {
    send_error('Invalid property ID.', 400);
}

$pdo = Database::getConnection();

// Verify ownership
$stmt = $pdo->prepare("SELECT id, landlord_id FROM properties WHERE id = :id LIMIT 1");
$stmt->execute(['id' => $id]);
$property = $stmt->fetch();

if (!$property) {
    send_error('Property not found.', 404);
}

if ((int)$property['landlord_id'] !== (int)$currentUser['id']) {
    send_error('Forbidden: You can only edit your own properties.', 403);
}

$title = isset($input['title']) ? trim($input['title']) : null;
$address = isset($input['address']) ? trim($input['address']) : null;
$city = isset($input['city']) ? trim($input['city']) : null;
$rentAmount = isset($input['rent_amount']) ? (float)$input['rent_amount'] : null;
$depositAmount = isset($input['deposit_amount']) ? (float)$input['deposit_amount'] : null;
$status = isset($input['status']) && in_array($input['status'], ['Occupied', 'Vacant', 'Maintenance'], true) ? $input['status'] : null;
$description = isset($input['description']) ? trim($input['description']) : null;

$updates = [];
$params = ['id' => $id];

if ($title !== null) { $updates[] = "title = :title"; $params['title'] = $title; }
if ($address !== null) { $updates[] = "address = :address"; $params['address'] = $address; }
if ($city !== null) { $updates[] = "city = :city"; $params['city'] = $city; }
if ($rentAmount !== null) { $updates[] = "rent_amount = :rent_amount"; $params['rent_amount'] = $rentAmount; }
if ($depositAmount !== null) { $updates[] = "deposit_amount = :deposit_amount"; $params['deposit_amount'] = $depositAmount; }
if ($status !== null) { $updates[] = "status = :status"; $params['status'] = $status; }
if ($description !== null) { $updates[] = "description = :description"; $params['description'] = $description; }

if (empty($updates)) {
    send_error('No update fields provided.', 400);
}

$sql = "UPDATE properties SET " . implode(", ", $updates) . " WHERE id = :id";
$stmt = $pdo->prepare($sql);
$stmt->execute($params);

audit_log($currentUser['id'], 'UPDATE_PROPERTY', 'properties', $id, 'Updated property details');

send_success('Property updated successfully.');


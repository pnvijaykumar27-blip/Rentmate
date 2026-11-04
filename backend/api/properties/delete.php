<?php
// RentMate AI - Delete Property API (Landlord Ownership Enforced)
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST' && $_SERVER['REQUEST_METHOD'] !== 'DELETE') {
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
$stmt = $pdo->prepare("SELECT id, landlord_id, title FROM properties WHERE id = :id LIMIT 1");
$stmt->execute(['id' => $id]);
$property = $stmt->fetch();

if (!$property) {
    send_error('Property not found.', 404);
}

if ((int)$property['landlord_id'] !== (int)$currentUser['id']) {
    send_error('Forbidden: You can only delete your own properties.', 403);
}

$delStmt = $pdo->prepare("DELETE FROM properties WHERE id = :id");
$delStmt->execute(['id' => $id]);

audit_log($currentUser['id'], 'DELETE_PROPERTY', 'properties', $id, "Deleted property: {$property['title']}");

send_success('Property deleted successfully.');


<?php
// RentMate AI - Leases List API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];
$isLandlord = ($currentUser['role'] === 'landlord');

$pdo = Database::getConnection();

$sql = "
    SELECT l.*,
           p.title AS property_title, p.address AS property_address, p.unit_number,
           t.name AS tenant_name, t.phone AS tenant_phone, t.email AS tenant_email,
           ll.name AS landlord_name, ll.phone AS landlord_phone
    FROM leases l
    INNER JOIN properties p ON l.property_id = p.id
    INNER JOIN users t ON l.tenant_id = t.id
    INNER JOIN users ll ON l.landlord_id = ll.id
    WHERE " . ($isLandlord ? "l.landlord_id = :user_id" : "l.tenant_id = :user_id") . "
    ORDER BY l.id DESC
";

$stmt = $pdo->prepare($sql);
$stmt->execute(['user_id' => $userId]);
$leases = $stmt->fetchAll();

send_success('Leases retrieved.', [
    'leases' => $leases
]);


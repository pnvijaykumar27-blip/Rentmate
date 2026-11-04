<?php
// RentMate AI - Create Property API (Landlord Only)
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$input = get_request_data();
$title = trim($input['title'] ?? '');
$address = trim($input['address'] ?? '');
$city = trim($input['city'] ?? '');
$unitNumber = trim($input['unit_number'] ?? '');
$rentAmount = (float)($input['rent_amount'] ?? 0);
$depositAmount = (float)($input['deposit_amount'] ?? 0);
$description = trim($input['description'] ?? '');
$status = in_array($input['status'] ?? '', ['Occupied', 'Vacant', 'Maintenance'], true) ? $input['status'] : 'Vacant';

if (empty($title) || empty($address) || empty($city) || $rentAmount <= 0) {
    send_error('Title, address, city, and a positive rent amount are required.', 400);
}

$pdo = Database::getConnection();

try {
    $stmt = $pdo->prepare("
        INSERT INTO properties (landlord_id, title, address, city, unit_number, rent_amount, deposit_amount, description, status)
        VALUES (:landlord_id, :title, :address, :city, :unit_number, :rent_amount, :deposit_amount, :description, :status)
    ");
    $stmt->execute([
        'landlord_id' => $currentUser['id'],
        'title' => $title,
        'address' => $address,
        'city' => $city,
        'unit_number' => $unitNumber,
        'rent_amount' => $rentAmount,
        'deposit_amount' => $depositAmount,
        'description' => $description,
        'status' => $status
    ]);

    $propertyId = (int)$pdo->lastInsertId();
    audit_log($currentUser['id'], 'CREATE_PROPERTY', 'properties', $propertyId, "Created property: {$title}");

    send_success('Property created successfully.', [
        'id' => (string)$propertyId,
        'name' => $title,
        'address' => $address,
        'status' => $status,
        'rentAmount' => '₹' . number_format($rentAmount) . ' / month'
    ], 201);
} catch (Exception $e) {
    send_error('Failed to create property.', 500);
}


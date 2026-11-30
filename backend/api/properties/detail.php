<?php
// RentMate AI - Property Detail API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$id = isset($_GET['id']) ? (int)$_GET['id'] : 0;
if ($id <= 0) {
    send_error('Invalid property ID.', 400);
}

$pdo = Database::getConnection();

$stmt = $pdo->prepare("
    SELECT p.*,
           COALESCE(NULLIF(TRIM(p.landlord_name), ''), u.name, 'Rajesh Mehta') AS resolved_landlord_name,
           COALESCE(NULLIF(TRIM(p.landlord_phone), ''), u.phone, '+91 98230 11223') AS resolved_landlord_phone,
           u.email AS landlord_email
    FROM properties p
    LEFT JOIN users u ON p.landlord_id = u.id
    WHERE p.id = :id
    LIMIT 1
");
$stmt->execute(['id' => $id]);
$property = $stmt->fetch();

if (!$property) {
    send_error('Property not found.', 404);
}

// Fetch property images
$imgStmt = $pdo->prepare("SELECT id, image_path, caption, is_primary FROM property_images WHERE property_id = :id");
$imgStmt->execute(['id' => $id]);
$images = $imgStmt->fetchAll();

// Fetch active tenant/lease if any
$leaseStmt = $pdo->prepare("
    SELECT l.id AS lease_id, l.start_date, l.end_date, l.rent_amount, l.deposit_amount, l.agreement_status,
           u.id AS tenant_id, u.name AS tenant_name, u.phone AS tenant_phone, u.email AS tenant_email
    FROM leases l
    INNER JOIN users u ON l.tenant_id = u.id
    WHERE l.property_id = :id AND l.agreement_status = 'Active'
    LIMIT 1
");
$leaseStmt->execute(['id' => $id]);
$activeLease = $leaseStmt->fetch() ?: null;

$response = [
    'id' => (string)$property['id'],
    'name' => $property['title'],
    'address' => $property['address'],
    'city' => $property['city'],
    'unitNumber' => $property['unit_number'] ?? '',
    'status' => $property['status'],
    'rentAmount' => '₹' . number_format((float)$property['rent_amount']) . ' / month',
    'depositAmount' => '₹' . number_format((float)$property['deposit_amount']),
    'description' => $property['description'] ?? '',
    'imageUrl' => $property['primary_image_url'] ?? '',
    'propertyType' => $property['property_type'] ?? 'Apartment',
    'bedrooms' => (int)($property['bhk'] ?? 2),
    'bathrooms' => (int)($property['bathrooms'] ?? 2),
    'areaSqFt' => (float)($property['area_sqft'] ?? 1000.0),
    'furnishing' => $property['furnishing'] ?? 'Semi-Furnished',
    'parking' => $property['parking'] ?? 'Covered',
    'amenities' => $property['amenities'] ?? 'Lift, Power Backup, 24x7 Security',
    'isDemo' => (bool)($property['is_demo'] ?? 0),
    'landlordName' => $property['resolved_landlord_name'] ?? 'Rajesh Mehta',
    'landlordPhone' => $property['resolved_landlord_phone'] ?? '+91 98230 11223',
    'landlord' => [
        'id' => (int)$property['landlord_id'],
        'name' => $property['resolved_landlord_name'] ?? 'Rajesh Mehta',
        'email' => $property['landlord_email'] ?? 'rajesh@rentmate.ai',
        'phone' => $property['resolved_landlord_phone'] ?? '+91 98230 11223'
    ],
    'activeTenant' => $activeLease ? [
        'id' => (int)$activeLease['tenant_id'],
        'name' => $activeLease['tenant_name'],
        'phone' => $activeLease['tenant_phone'],
        'leaseEnds' => date('d F Y', strtotime($activeLease['end_date']))
    ] : null,
    'images' => $images
];

send_success('Property details retrieved.', $response);


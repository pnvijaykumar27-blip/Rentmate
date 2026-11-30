<?php
// RentMate AI - Nearby Properties API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$lat = isset($_GET['lat']) ? (float)$_GET['lat'] : 13.0827;
$lng = isset($_GET['lng']) ? (float)$_GET['lng'] : 80.2707;
$limit = min(30, max(1, (int)($_GET['limit'] ?? 15)));

$pdo = Database::getConnection();
$stmt = $pdo->prepare("
    SELECT p.*, COALESCE(NULLIF(TRIM(p.landlord_name), ''), u.name, 'Rajesh Mehta') AS resolved_landlord_name,
           COALESCE(NULLIF(TRIM(p.landlord_phone), ''), u.phone, '+91 98230 11223') AS resolved_landlord_phone
    FROM properties p
    LEFT JOIN users u ON p.landlord_id = u.id
    WHERE p.status = 'Vacant'
    ORDER BY p.id DESC
    LIMIT {$limit}
");
$stmt->execute();
$rows = $stmt->fetchAll();

$properties = array_map(function ($row) {
    return [
        'id' => (string)$row['id'],
        'name' => $row['title'],
        'address' => $row['address'],
        'city' => $row['city'],
        'propertyType' => $row['property_type'] ?? 'Apartment',
        'bedrooms' => (int)($row['bhk'] ?? 2),
        'bathrooms' => (int)($row['bathrooms'] ?? 2),
        'areaSqFt' => (float)($row['area_sqft'] ?? 1000),
        'rentAmount' => '₹' . number_format((float)$row['rent_amount']) . ' / month',
        'depositAmount' => (float)($row['deposit_amount'] ?? 0),
        'furnishing' => $row['furnishing'] ?? 'Semi-Furnished',
        'imageUrl' => $row['primary_image_url'] ?? '',
        'status' => $row['status'],
        'landlordName' => $row['resolved_landlord_name'],
        'landlordPhone' => $row['resolved_landlord_phone'],
        'isDemo' => (bool)($row['is_demo'] ?? false)
    ];
}, $rows);

send_success('Nearby properties retrieved.', [
    'lat' => $lat,
    'lng' => $lng,
    'properties' => $properties
]);

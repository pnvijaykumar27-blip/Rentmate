<?php
// RentMate AI - Location-Based Property Search API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$location = trim((string)($_GET['location'] ?? ''));
$bhk = isset($_GET['bhk']) && $_GET['bhk'] !== '' ? (int)$_GET['bhk'] : null;
$propertyType = trim((string)($_GET['property_type'] ?? ''));
$furnishing = trim((string)($_GET['furnishing'] ?? ''));
$minRent = isset($_GET['min_rent']) && $_GET['min_rent'] !== '' ? (float)$_GET['min_rent'] : null;
$maxRent = isset($_GET['max_rent']) && $_GET['max_rent'] !== '' ? (float)$_GET['max_rent'] : null;
$availableOnly = isset($_GET['available_only']) && ($_GET['available_only'] === '1' || $_GET['available_only'] === 'true');
$page = max(1, (int)($_GET['page'] ?? 1));
$limit = min(50, max(1, (int)($_GET['limit'] ?? 10)));
$offset = ($page - 1) * $limit;

$pdo = Database::getConnection();

$where = ["1=1"];
$params = [];

if ($location !== '' && strcasecmp($location, 'All') !== 0) {
    $where[] = "(p.address LIKE :loc OR p.city LIKE :loc OR p.title LIKE :loc)";
    $params['loc'] = '%' . $location . '%';
}
if ($bhk !== null && $bhk > 0) {
    $where[] = "p.bhk = :bhk";
    $params['bhk'] = $bhk;
}
if ($propertyType !== '' && strcasecmp($propertyType, 'All') !== 0) {
    $where[] = "p.property_type = :ptype";
    $params['ptype'] = $propertyType;
}
if ($furnishing !== '' && strcasecmp($furnishing, 'All') !== 0) {
    $where[] = "p.furnishing = :furn";
    $params['furn'] = $furnishing;
}
if ($minRent !== null) {
    $where[] = "p.rent_amount >= :min_rent";
    $params['min_rent'] = $minRent;
}
if ($maxRent !== null) {
    $where[] = "p.rent_amount <= :max_rent";
    $params['max_rent'] = $maxRent;
}
if ($availableOnly) {
    $where[] = "p.status = 'Vacant'";
}

$whereSql = implode(' AND ', $where);

$countStmt = $pdo->prepare("SELECT COUNT(*) FROM properties p WHERE {$whereSql}");
$countStmt->execute($params);
$total = (int)$countStmt->fetchColumn();

$sql = "
    SELECT p.*, COALESCE(NULLIF(TRIM(p.landlord_name), ''), u.name, 'Rajesh Mehta') AS resolved_landlord_name,
           COALESCE(NULLIF(TRIM(p.landlord_phone), ''), u.phone, '+91 98230 11223') AS resolved_landlord_phone
    FROM properties p
    LEFT JOIN users u ON p.landlord_id = u.id
    WHERE {$whereSql}
    ORDER BY p.id DESC
    LIMIT {$limit} OFFSET {$offset}
";
$stmt = $pdo->prepare($sql);
$stmt->execute($params);
$rows = $stmt->fetchAll();

$properties = array_map(function ($row) {
    return [
        'id' => (string)$row['id'],
        'name' => $row['title'],
        'address' => $row['address'],
        'city' => $row['city'],
        'unitNumber' => $row['unit_number'] ?? '',
        'propertyType' => $row['property_type'] ?? 'Apartment',
        'bedrooms' => (int)($row['bhk'] ?? 2),
        'bathrooms' => (int)($row['bathrooms'] ?? 2),
        'areaSqFt' => (float)($row['area_sqft'] ?? 1000),
        'rentAmount' => '₹' . number_format((float)$row['rent_amount']) . ' / month',
        'depositAmount' => (float)($row['deposit_amount'] ?? 0),
        'furnishing' => $row['furnishing'] ?? 'Semi-Furnished',
        'parking' => $row['parking'] ?? 'Covered',
        'description' => $row['description'] ?? '',
        'amenities' => $row['amenities'] ?? '',
        'imageUrl' => $row['primary_image_url'] ?? '',
        'status' => $row['status'],
        'landlordName' => $row['resolved_landlord_name'],
        'landlordPhone' => $row['resolved_landlord_phone'],
        'isDemo' => (bool)($row['is_demo'] ?? false)
    ];
}, $rows);

send_success('Properties retrieved.', [
    'properties' => $properties,
    'pagination' => [
        'page' => $page,
        'limit' => $limit,
        'total' => $total,
        'hasMore' => ($offset + count($properties)) < $total
    ]
]);

<?php
// RentMate AI - High-Performance Optimized Properties API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

// Enable client and proxy cache for fast subsequent loads
header('Cache-Control: private, max-age=30');

// Optional auth: guests, tenants and landlords can view public listings
$token = get_bearer_token();
$currentUser = $token ? require_auth() : null;

$pdo = Database::getConnection();

// Query Filters & Pagination parameters
$city = isset($_GET['city']) ? trim($_GET['city']) : '';
$district = isset($_GET['district']) ? trim($_GET['district']) : '';
$locality = isset($_GET['locality']) ? trim($_GET['locality']) : '';
$location = isset($_GET['location']) ? trim($_GET['location']) : '';
$search = isset($_GET['search']) ? trim($_GET['search']) : '';
$status = isset($_GET['status']) ? trim($_GET['status']) : '';
$propertyType = isset($_GET['property_type']) ? trim($_GET['property_type']) : '';
$bhk = isset($_GET['bhk']) && (int)$_GET['bhk'] > 0 ? (int)$_GET['bhk'] : null;
$minRent = isset($_GET['min_rent']) ? (float)$_GET['min_rent'] : null;
$maxRent = isset($_GET['max_rent']) ? (float)$_GET['max_rent'] : null;
$sort = isset($_GET['sort']) ? trim($_GET['sort']) : '';
$page = max(1, (int)($_GET['page'] ?? 1));
$limit = min(50, max(1, (int)($_GET['limit'] ?? 10))); // 10 properties per request
$offset = ($page - 1) * $limit;

$where = ["1=1"];
$params = [];

// Landlord specific filter
if ($currentUser && $currentUser['role'] === 'landlord' && isset($_GET['my_properties'])) {
    $where[] = "p.landlord_id = :landlord_id";
    $params['landlord_id'] = $currentUser['id'];
}

// City filter
if (!empty($city) && strtolower($city) !== 'all') {
    $where[] = "(p.city LIKE :city OR p.address LIKE :city)";
    $params['city'] = "%{$city}%";
}

if (!empty($district) && strtolower($district) !== 'all') {
    $where[] = "p.district = :district";
    $params['district'] = $district;
}

if (!empty($locality) && strtolower($locality) !== 'all') {
    $where[] = "(p.locality LIKE :locality OR p.address LIKE :locality)";
    $params['locality'] = "%{$locality}%";
}

// Optimized Location filtering across Tamil Nadu
if (!empty($location) && strtolower($location) !== 'all') {
    $where[] = "(p.address LIKE :location OR p.city LIKE :location OR p.district LIKE :location OR p.locality LIKE :location OR p.title LIKE :location)";
    $params['location'] = "%{$location}%";
}

// Search text filtering
if (!empty($search)) {
    $where[] = "(p.title LIKE :search OR p.address LIKE :search OR p.city LIKE :search OR p.property_type LIKE :search)";
    $params['search'] = "%{$search}%";
}

// Status filter
if (!empty($status) && strtolower($status) !== 'all') {
    $where[] = "p.status = :status";
    $params['status'] = $status;
}

// Property type filter (Apartment, House, Villa, Studio)
if (!empty($propertyType) && strtolower($propertyType) !== 'all') {
    $where[] = "(p.property_type LIKE :property_type OR p.title LIKE :property_type)";
    $params['property_type'] = "%{$propertyType}%";
}

// BHK filter
if ($bhk !== null) {
    if ($bhk >= 3) {
        $where[] = "p.bhk >= 3";
    } else {
        $where[] = "p.bhk = :bhk";
        $params['bhk'] = $bhk;
    }
}

// Rent range filters
if ($minRent !== null && $minRent > 0) {
    $where[] = "p.rent_amount >= :min_rent";
    $params['min_rent'] = $minRent;
}

if ($maxRent !== null && $maxRent > 0) {
    $where[] = "p.rent_amount <= :max_rent";
    $params['max_rent'] = $maxRent;
}

$whereClause = implode(" AND ", $where);

// Sorting logic using indexed columns
$orderBy = "p.is_demo DESC, p.id DESC";
if ($sort === 'rent_asc' || $sort === 'lowest_rent' || $sort === 'Lowest Rent' || $sort === 'Rent: Low to High') {
    $orderBy = "p.rent_amount ASC, p.id DESC";
} elseif ($sort === 'rent_desc' || $sort === 'highest_rent' || $sort === 'Highest Rent' || $sort === 'Rent: High to Low') {
    $orderBy = "p.rent_amount DESC, p.id DESC";
}

// Fast count query
$countStmt = $pdo->prepare("SELECT COUNT(*) FROM properties p WHERE {$whereClause}");
$countStmt->execute($params);
$totalRecords = (int)$countStmt->fetchColumn();

// Optimized select query with LIMIT and OFFSET
$sql = "
    SELECT p.id, p.title, p.address, p.city, p.unit_number,
           p.rent_amount, p.deposit_amount, p.status,
           p.property_type, p.bhk, p.bathrooms, p.area_sqft, p.furnishing, p.parking, p.amenities, p.is_demo,
           p.primary_image_url,
           COALESCE(NULLIF(TRIM(p.landlord_name), ''), u.name, 'Rajesh Mehta') AS landlord_name,
           COALESCE(NULLIF(TRIM(p.landlord_phone), ''), u.phone, '+91 98230 11223') AS landlord_phone
    FROM properties p
    LEFT JOIN users u ON p.landlord_id = u.id
    WHERE {$whereClause}
    ORDER BY {$orderBy}
    LIMIT :limit OFFSET :offset
";

$stmt = $pdo->prepare($sql);
foreach ($params as $key => $val) {
    $stmt->bindValue($key, $val);
}
$stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
$stmt->bindValue(':offset', $offset, PDO::PARAM_INT);
$stmt->execute();
$rows = $stmt->fetchAll();

$formatted = array_map(function ($row) {
    return [
        'id' => (string)$row['id'],
        'name' => $row['title'],
        'address' => $row['address'],
        'city' => $row['city'],
        'unitNumber' => $row['unit_number'] ?? '',
        'status' => $row['status'],
        'rentAmount' => '₹' . number_format((float)$row['rent_amount']) . ' / month',
        'rawRent' => (float)$row['rent_amount'],
        'depositAmount' => (float)$row['deposit_amount'],
        'imageUrl' => $row['primary_image_url'] ?? '',
        'landlordName' => $row['landlord_name'] ?? 'Rajesh Mehta',
        'landlordPhone' => $row['landlord_phone'] ?? '+91 98230 11223',
        'propertyType' => $row['property_type'] ?? 'Apartment',
        'bedrooms' => (int)($row['bhk'] ?? 2),
        'bathrooms' => (int)($row['bathrooms'] ?? 2),
        'areaSqFt' => (float)($row['area_sqft'] ?? 1000.0),
        'furnishing' => $row['furnishing'] ?? 'Semi-Furnished',
        'parking' => $row['parking'] ?? 'Covered',
        'amenities' => $row['amenities'] ?? 'Lift, Power Backup, 24x7 Security',
        'isDemo' => (bool)($row['is_demo'] ?? 0)
    ];
}, $rows);

$totalPages = (int)ceil($totalRecords / $limit);
$hasMore = $page < $totalPages;

send_success('Properties retrieved.', [
    'properties' => $formatted,
    'pagination' => [
        'total' => $totalRecords,
        'page' => $page,
        'limit' => $limit,
        'pages' => $totalPages,
        'hasMore' => $hasMore
    ]
]);

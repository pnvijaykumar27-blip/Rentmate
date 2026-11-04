<?php
// RentMate AI - List Properties API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

// Optional auth: tenants, landlords or guests can view properties
$token = get_bearer_token();
$currentUser = $token ? require_auth() : null;

$pdo = Database::getConnection();

// Filters & Pagination
$city = isset($_GET['city']) ? trim($_GET['city']) : '';
$status = isset($_GET['status']) ? trim($_GET['status']) : '';
$minRent = isset($_GET['min_rent']) ? (float)$_GET['min_rent'] : null;
$maxRent = isset($_GET['max_rent']) ? (float)$_GET['max_rent'] : null;
$page = max(1, (int)($_GET['page'] ?? 1));
$limit = min(50, max(1, (int)($_GET['limit'] ?? 20)));
$offset = ($page - 1) * $limit;

$where = ["1=1"];
$params = [];

// If landlord is logged in and specifically requests their own
if ($currentUser && $currentUser['role'] === 'landlord' && isset($_GET['my_properties'])) {
    $where[] = "p.landlord_id = :landlord_id";
    $params['landlord_id'] = $currentUser['id'];
}

if (!empty($city)) {
    $where[] = "p.city LIKE :city";
    $params['city'] = "%{$city}%";
}

if (!empty($status)) {
    $where[] = "p.status = :status";
    $params['status'] = $status;
}

if ($minRent !== null) {
    $where[] = "p.rent_amount >= :min_rent";
    $params['min_rent'] = $minRent;
}

if ($maxRent !== null) {
    $where[] = "p.rent_amount <= :max_rent";
    $params['max_rent'] = $maxRent;
}

$whereClause = implode(" AND ", $where);

// Count total
$countStmt = $pdo->prepare("SELECT COUNT(*) FROM properties p WHERE {$whereClause}");
$countStmt->execute($params);
$totalRecords = (int)$countStmt->fetchColumn();

// Fetch records
$sql = "
    SELECT p.id, p.title, p.address, p.city, p.unit_number,
           p.rent_amount, p.deposit_amount, p.status, p.description,
           p.primary_image_url, u.name AS landlord_name, u.phone AS landlord_phone
    FROM properties p
    LEFT JOIN users u ON p.landlord_id = u.id
    WHERE {$whereClause}
    ORDER BY p.id ASC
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
        'description' => $row['description'] ?? '',
        'landlordName' => $row['landlord_name'] ?? '',
        'landlordPhone' => $row['landlord_phone'] ?? ''
    ];
}, $rows);

send_success('Properties retrieved.', [
    'properties' => $formatted,
    'pagination' => [
        'total' => $totalRecords,
        'page' => $page,
        'limit' => $limit,
        'pages' => ceil($totalRecords / $limit)
    ]
]);


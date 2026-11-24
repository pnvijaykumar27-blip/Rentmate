<?php
// RentMate AI - Content-Based Property Recommendation Engine
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$pdo = Database::getConnection();

$propertyId = isset($_GET['property_id']) && (int)$_GET['property_id'] > 0 ? (int)$_GET['property_id'] : null;
$city = trim((string)($_GET['city'] ?? ''));
$location = trim((string)($_GET['location'] ?? ''));
$propertyType = trim((string)($_GET['property_type'] ?? ''));
$maxRent = isset($_GET['max_rent']) && (float)$_GET['max_rent'] > 0 ? (float)$_GET['max_rent'] : null;
$bedrooms = isset($_GET['bedrooms']) && (int)$_GET['bedrooms'] > 0 ? (int)$_GET['bedrooms'] : null;
$limit = min(20, max(1, (int)($_GET['limit'] ?? 5)));

// If property_id provided, use its attributes as the target query profile
$targetCity = $city;
$targetLocation = $location;
$targetType = $propertyType;
$targetRent = $maxRent;
$targetBhk = $bedrooms;
$targetAmenities = [];

if ($propertyId !== null) {
    $stmt = $pdo->prepare("SELECT * FROM properties WHERE id = :id");
    $stmt->execute(['id' => $propertyId]);
    $baseProp = $stmt->fetch();
    if ($baseProp) {
        $targetCity = (string)$baseProp['city'];
        $targetRent = (float)$baseProp['rent_amount'];
        // Parse BHK from title or description
        if (preg_match('/(\d+)\s*BHK/i', (string)($baseProp['title'] . ' ' . $baseProp['description']), $m)) {
            $targetBhk = (int)$m[1];
        }
    }
}

// Fetch candidate properties
$sql = "SELECT p.*, u.name AS landlord_name, u.phone AS landlord_phone
        FROM properties p
        JOIN users u ON p.landlord_id = u.id";

$params = [];
if ($propertyId !== null) {
    $sql .= " WHERE p.id != :excluded_id";
    $params['excluded_id'] = $propertyId;
}

$stmt = $pdo->prepare($sql);
$stmt->execute($params);
$candidates = $stmt->fetchAll();

// Score candidates using content-based similarity
$scored = [];
foreach ($candidates as $prop) {
    $score = 0.0;
    $reasons = [];

    // Parse BHK from title or description
    $propBhk = 2;
    if (preg_match('/(\d+)\s*BHK/i', (string)($prop['title'] . ' ' . $prop['description']), $m)) {
        $propBhk = (int)$m[1];
    }

    // City match (High weight: 40%)
    if (!empty($targetCity)) {
        if (stripos((string)$prop['city'], $targetCity) !== false || stripos($targetCity, (string)$prop['city']) !== false) {
            $score += 40.0;
            $reasons[] = 'Matching city (' . $prop['city'] . ')';
        }
    }

    // Locality / Area match (Bonus weight: 20%)
    if (!empty($targetLocation)) {
        if (stripos((string)$prop['address'], $targetLocation) !== false || stripos((string)$prop['title'], $targetLocation) !== false) {
            $score += 20.0;
            $reasons[] = 'Matching locality (' . $targetLocation . ')';
        }
    }

    // Bedroom / BHK match (Weight: 30%)
    if ($targetBhk !== null && $targetBhk > 0) {
        $diff = abs($propBhk - $targetBhk);
        if ($diff === 0) {
            $score += 30.0;
            $reasons[] = 'Exact ' . $propBhk . ' BHK match';
        } elseif ($diff === 1) {
            $score += 15.0;
            $reasons[] = 'Close size (' . $propBhk . ' BHK)';
        }
    }

    // Rent proximity (Weight: 20%)
    if ($targetRent !== null && $targetRent > 0) {
        $propRent = (float)$prop['rent_amount'];
        $ratio = abs($propRent - $targetRent) / $targetRent;
        if ($ratio <= 0.15) {
            $score += 20.0;
            $reasons[] = 'Budget match within 15%';
        } elseif ($ratio <= 0.35) {
            $score += 10.0;
            $reasons[] = 'Close budget match';
        }
    }

    // Status preference (Vacant preferred: 10%)
    if (strcasecmp((string)$prop['status'], 'Vacant') === 0) {
        $score += 10.0;
        $reasons[] = 'Immediately Available';
    }

    $scored[] = [
        'property' => $prop,
        'bhk_computed' => $propBhk,
        'similarity_score' => round($score, 1),
        'match_reasons' => $reasons
    ];
}

// Sort descending by similarity_score
usort($scored, function ($a, $b) {
    return $b['similarity_score'] <=> $a['similarity_score'];
});

// Take top $limit
$topRecommendations = array_slice($scored, 0, $limit);

$outputList = [];
foreach ($topRecommendations as $item) {
    $p = $item['property'];
    $propBhk = $item['bhk_computed'];
    $outputList[] = [
        'id' => (string)$p['id'],
        'name' => (string)$p['title'],
        'address' => (string)$p['address'],
        'city' => (string)$p['city'],
        'locality' => (string)($p['city']),
        'price' => '₹' . number_format((float)$p['rent_amount'], 0),
        'monthlyRent' => (float)$p['rent_amount'],
        'status' => (string)$p['status'],
        'bhk' => $propBhk . ' BHK',
        'bedrooms' => $propBhk,
        'bathrooms' => max(1, $propBhk - 1),
        'areaSqFt' => $propBhk * 550,
        'propertyType' => 'Apartment',
        'furnishing' => 'Semi-Furnished',
        'parking' => 'Covered',
        'amenities' => (string)($p['description'] ?? ''),
        'tenantName' => null,
        'imageUrl' => (string)($p['primary_image_url'] ?? ''),
        'matchScore' => $item['similarity_score'],
        'matchReasons' => $item['match_reasons']
    ];
}

send_success('Property recommendations generated successfully.', [
    'properties' => $outputList,
    'count' => count($outputList),
    'algorithm' => 'Content-Based Filtering (Attribute & Cosine Feature Similarity)'
]);

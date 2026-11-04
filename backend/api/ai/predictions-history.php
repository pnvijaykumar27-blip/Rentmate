<?php
// RentMate AI - Rental Price Prediction History API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];
$pdo = Database::getConnection();

$stmt = $pdo->prepare("
    SELECT id, property_id, input_features, predicted_rent, 
           estimated_min_rent, estimated_max_rent, model_version, created_at
    FROM ai_rental_predictions
    WHERE user_id = :uid
    ORDER BY id DESC
    LIMIT 50
");
$stmt->execute(['uid' => $userId]);
$rows = $stmt->fetchAll();

$formatted = array_map(function ($row) {
    $features = json_decode($row['input_features'] ?? '{}', true) ?: [];
    $bhk = $features['bhk'] ?? 2;
    $type = $features['property_type'] ?? 'Apartment';
    $locality = $features['locality'] ?? '';
    $city = $features['city'] ?? '';
    $area = $features['area_sqft'] ?? 0;
    $furnishing = $features['furnishing'] ?? '';

    $summary = "{$bhk} BHK {$type} in {$locality}, {$city} ({$area} sq ft)";

    return [
        'id' => (string)$row['id'],
        'summary' => $summary,
        'predictedRent' => '₹' . number_format((float)$row['predicted_rent']),
        'predictedRentAmount' => (float)$row['predicted_rent'],
        'estimatedRange' => '₹' . number_format((float)$row['estimated_min_rent']) . ' – ₹' . number_format((float)$row['estimated_max_rent']),
        'modelVersion' => $row['model_version'],
        'date' => date('j F Y, g:i A', strtotime($row['created_at'])),
        'features' => $features
    ];
}, $rows);

send_success('Prediction history retrieved.', [
    'history' => $formatted
]);

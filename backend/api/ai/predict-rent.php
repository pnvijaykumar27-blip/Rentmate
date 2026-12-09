<?php
// RentMate AI - Rental Price Prediction Proxy & Storage API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

// 1. Authenticate user
$currentUser = require_auth();
$userId = (int)$currentUser['id'];

// 2. Validate & normalize inputs
$input = get_request_data();

$state = trim((string)($input['state'] ?? 'Tamil Nadu'));
$district = trim((string)($input['district'] ?? ''));
$city = trim((string)($input['city'] ?? 'Chennai'));
$locality = trim((string)($input['locality'] ?? ''));
$street = trim((string)($input['street'] ?? ''));
$pinCode = trim((string)($input['pin_code'] ?? $input['pincode'] ?? ''));
$latitude = isset($input['latitude']) && $input['latitude'] !== '' ? $input['latitude'] : null;
$longitude = isset($input['longitude']) && $input['longitude'] !== '' ? $input['longitude'] : null;
$propertyType = trim((string)($input['property_type'] ?? 'Apartment'));
$bhk = (int)($input['bhk'] ?? $input['bedrooms'] ?? 2);
$bathrooms = (int)($input['bathrooms'] ?? 2);
$areaSqft = (float)($input['built_up_area'] ?? $input['area_sqft'] ?? $input['area_sq_ft'] ?? $input['area'] ?? 1000);
$furnishing = trim((string)($input['furnishing'] ?? $input['furnishing_status'] ?? 'Semi-Furnished'));
$parking = trim((string)($input['parking'] ?? $input['parking_availability'] ?? 'Covered'));
$propertyAge = (int)($input['property_age'] ?? $input['age'] ?? 5);
$propertyId = isset($input['property_id']) && (int)$input['property_id'] > 0 ? (int)$input['property_id'] : null;

// Collect amenities from array, string or individual boolean keys
$amenities = [];
if (isset($input['amenities'])) {
    if (is_array($input['amenities'])) {
        $amenities = $input['amenities'];
    } elseif (is_string($input['amenities'])) {
        $amenities = array_filter(array_map('trim', explode(',', $input['amenities'])));
    }
}
$individualAmenities = [
    'Lift' => !empty($input['lift']),
    'Gym' => !empty($input['gym']),
    'Swimming Pool' => !empty($input['swimming_pool']) || !empty($input['swimming pool']) || !empty($input['pool']),
    'Security' => !empty($input['security']),
    'Clubhouse' => !empty($input['clubhouse']),
    'Power Backup' => !empty($input['power_backup']) || !empty($input['power backup']),
    'Garden' => !empty($input['garden'])
];
foreach ($individualAmenities as $name => $present) {
    if ($present && !in_array($name, $amenities, true)) {
        $amenities[] = $name;
    }
}

// Validation checks
$errors = [];
if (empty($city)) {
    $errors['city'] = 'City is required.';
}
if (empty($locality) && empty($pinCode) && ($latitude === null || $longitude === null)) {
    $errors['locality'] = 'Locality, PIN code, or map coordinates are required.';
}
if (!empty($pinCode) && !preg_match('/^\d{6}$/', $pinCode)) {
    $errors['pin_code'] = 'PIN code must be exactly 6 numeric digits.';
}
if ($latitude !== null && (!is_numeric($latitude) || (float)$latitude < -90 || (float)$latitude > 90)) {
    $errors['latitude'] = 'Latitude must be between -90 and 90.';
}
if ($longitude !== null && (!is_numeric($longitude) || (float)$longitude < -180 || (float)$longitude > 180)) {
    $errors['longitude'] = 'Longitude must be between -180 and 180.';
}
if ($bhk < 1 || $bhk > 10) {
    $errors['bhk'] = 'BHK must be between 1 and 10.';
}
if ($bathrooms < 1 || $bathrooms > 10) {
    $errors['bathrooms'] = 'Bathrooms must be between 1 and 10.';
}
if ($areaSqft < 100 || $areaSqft > 20000) {
    $errors['area_sqft'] = 'Built-up area must be between 100 and 20,000 sq ft.';
}

if (!empty($errors)) {
    send_error('Input validation failed.', 422, $errors);
}

// 3. Prepare payload for Python ML Service
$mlServiceUrl = getenv('ML_SERVICE_URL') ?: 'http://127.0.0.1:5000/predict-rent';

$mlPayload = [
    'state' => $state,
    'district' => $district,
    'city' => $city,
    'locality' => $locality,
    'street' => $street,
    'pin_code' => $pinCode,
    'latitude' => $latitude !== null ? (float)$latitude : null,
    'longitude' => $longitude !== null ? (float)$longitude : null,
    'property_type' => $propertyType,
    'bhk' => $bhk,
    'bathrooms' => $bathrooms,
    'area_sqft' => $areaSqft,
    'built_up_area' => $areaSqft,
    'furnishing' => $furnishing,
    'parking' => $parking,
    'amenities' => array_values($amenities),
    'property_age' => $propertyAge,
    'lift' => in_array('Lift', $amenities, true) || !empty($input['lift']) ? 1 : 0,
    'gym' => in_array('Gym', $amenities, true) || !empty($input['gym']) ? 1 : 0,
    'swimming_pool' => in_array('Swimming Pool', $amenities, true) || !empty($input['swimming_pool']) || !empty($input['pool']) ? 1 : 0,
    'security' => in_array('Security', $amenities, true) || !empty($input['security']) ? 1 : 0,
    'clubhouse' => in_array('Clubhouse', $amenities, true) || !empty($input['clubhouse']) ? 1 : 0,
    'power_backup' => in_array('Power Backup', $amenities, true) || !empty($input['power_backup']) ? 1 : 0,
    'garden' => in_array('Garden', $amenities, true) || !empty($input['garden']) ? 1 : 0
];

// Call Python Flask ML service via curl with timeout
$ch = curl_init($mlServiceUrl);
curl_setopt_array($ch, [
    CURLOPT_POST => true,
    CURLOPT_POSTFIELDS => json_encode($mlPayload),
    CURLOPT_HTTPHEADER => [
        'Content-Type: application/json',
        'Accept: application/json'
    ],
    CURLOPT_RETURNTRANSFER => true,
    CURLOPT_CONNECTTIMEOUT => 3,
    CURLOPT_TIMEOUT => 8
]);

$mlResponseRaw = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
$curlErr = curl_error($ch);
curl_close($ch);

if ($mlResponseRaw === false || $httpCode !== 200) {
    send_error(
        'The RentMate Machine Learning service is temporarily unreachable (' . ($curlErr ?: "HTTP {$httpCode}") . '). Please ensure the ML service is running on port 5000.',
        503
    );
}

$mlResult = json_decode((string)$mlResponseRaw, true);
if (!is_array($mlResult) || ($mlResult['status'] ?? '') !== 'success') {
    $errDetail = $mlResult['message'] ?? 'Invalid response received from ML prediction engine.';
    send_error("ML Engine Error: {$errDetail}", 502);
}

$data = $mlResult['data'] ?? [];
$predictedRent = (float)($data['predicted_rent'] ?? 0.0);
$minRent = (float)($data['estimated_min_rent'] ?? ($predictedRent * 0.90));
$maxRent = (float)($data['estimated_max_rent'] ?? ($predictedRent * 1.10));
$modelVersion = (string)($data['model_version'] ?? 'v1.0-rf');
$confidence = (string)($data['confidence'] ?? 'High');
$explanation = (string)($data['explanation'] ?? 'Estimate based on property type, BHK, area, locality, and amenities.');

if ($predictedRent <= 0) {
    send_error('Prediction calculation failed. Please verify input parameters.', 500);
}

// 4. Save prediction record to MySQL
$pdo = Database::getConnection();
try {
    $stmt = $pdo->prepare("
        INSERT INTO ai_rental_predictions (
            user_id, property_id, input_features, predicted_rent, 
            estimated_min_rent, estimated_max_rent, model_version, created_at
        ) VALUES (
            :user_id, :property_id, :input_features, :predicted_rent, 
            :min_rent, :max_rent, :model_version, NOW()
        )
    ");
    $stmt->execute([
        'user_id' => $userId,
        'property_id' => $propertyId,
        'input_features' => json_encode($mlPayload, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE),
        'predicted_rent' => $predictedRent,
        'min_rent' => $minRent,
        'max_rent' => $maxRent,
        'model_version' => $modelVersion
    ]);
    $predictionId = (int)$pdo->lastInsertId();

    audit_log($userId, 'AI_PREDICT_RENT', 'ai_rental_predictions', $predictionId, "Predicted rent: ₹" . number_format($predictedRent));
} catch (Exception $e) {
    // If persistence encounters an error, proceed with the prediction while logging
    error_log("Failed to persist prediction history: " . $e->getMessage());
    $predictionId = 0;
}

$locationInsights = isset($data['location_insights']) && is_array($data['location_insights']) ? $data['location_insights'] : null;
$resolvedLocality = $locationInsights['locality'] ?? $locality;
$resolvedCity = ucfirst((string)($locationInsights['city'] ?? $city));

// 5. Return structured response to Android
send_success('Rental price predicted successfully.', [
    'predictionId' => (string)$predictionId,
    'predictedRent' => '₹' . number_format($predictedRent),
    'predictedRentAmount' => $predictedRent,
    'estimatedMinRent' => '₹' . number_format($minRent),
    'estimatedMaxRent' => '₹' . number_format($maxRent),
    'estimatedRange' => '₹' . number_format($minRent) . ' – ₹' . number_format($maxRent),
    'currency' => 'INR',
    'modelVersion' => $modelVersion,
    'confidence' => $confidence,
    'explanation' => $explanation,
    'inputSummary' => "{$bhk} BHK {$propertyType} in {$resolvedLocality}, {$resolvedCity} ({$areaSqft} sq ft, {$furnishing})",
    'predictionStatus' => 'Completed',
    'locationInsights' => $locationInsights,
    'disclaimer' => 'This is an AI-generated statistical estimate based on recent housing rental market data, not an appraisal or guaranteed price.'
]);

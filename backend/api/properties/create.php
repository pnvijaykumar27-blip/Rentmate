<?php
// RentMate AI - Create Property API (Landlord Only, Photo Upload Supported)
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
$landlordName = trim($input['landlord_name'] ?? '');
$landlordPhone = trim($input['landlord_phone'] ?? '');

if (empty($landlordName)) {
    $landlordName = $currentUser['name'] ?? 'Rajesh Mehta';
}

if (!empty($landlordPhone)) {
    $cleanPhone = preg_replace('/[^0-9+]/', '', $landlordPhone);
    $digits = preg_replace('/[^0-9]/', '', $cleanPhone);
    if (strlen($digits) < 10 || strlen($digits) > 13) {
        send_error('Manager phone number must be a valid 10-digit mobile number.', 400);
    }
    $landlordPhone = $cleanPhone;
} else {
    $landlordPhone = $currentUser['phone'] ?? '+91 98230 11223';
}

if (empty($title) || empty($address) || empty($city) || $rentAmount <= 0) {
    send_error('Title, address, city, and a positive rent amount are required.', 400);
}

$uploadedImageUrl = null;
$file = $_FILES['photo'] ?? $_FILES['image'] ?? null;
if ($file && is_array($file) && !empty($file['tmp_name']) && $file['error'] === UPLOAD_ERR_OK) {
    $maxBytes = 10 * 1024 * 1024; // 10MB
    if ($file['size'] > $maxBytes) {
        send_error('Property image exceeds maximum size of 10MB.', 400);
    }

    $finfo = new finfo(FILEINFO_MIME_TYPE);
    $mimeType = $finfo->file($file['tmp_name']);
    $allowedMimes = [
        'image/jpeg' => 'jpg',
        'image/jpg'  => 'jpg',
        'image/png'  => 'png',
        'image/webp' => 'webp'
    ];

    if (!isset($allowedMimes[$mimeType])) {
        send_error('Invalid image type. Allowed formats: JPG, PNG, WEBP.', 400);
    }

    $uploadDir = realpath(__DIR__ . '/../../uploads/properties');
    if (!$uploadDir) {
        @mkdir(__DIR__ . '/../../uploads/properties', 0777, true);
        $uploadDir = realpath(__DIR__ . '/../../uploads/properties');
    }

    if (!$uploadDir) {
        send_error('Server upload directory not configured.', 500);
    }

    $extension = $allowedMimes[$mimeType];
    $filename = sprintf('prop_%d_%d_%s.%s', (int)$currentUser['id'], time(), bin2hex(random_bytes(4)), $extension);
    $targetPath = $uploadDir . DIRECTORY_SEPARATOR . $filename;

    if (move_uploaded_file($file['tmp_name'], $targetPath)) {
        $uploadedImageUrl = 'uploads/properties/' . $filename;
    }
}

$pdo = Database::getConnection();

try {
    $pdo->beginTransaction();

    $stmt = $pdo->prepare("
        INSERT INTO properties (landlord_id, landlord_name, landlord_phone, title, address, city, unit_number, rent_amount, deposit_amount, description, status, primary_image_url)
        VALUES (:landlord_id, :landlord_name, :landlord_phone, :title, :address, :city, :unit_number, :rent_amount, :deposit_amount, :description, :status, :primary_image_url)
    ");
    $stmt->execute([
        'landlord_id' => $currentUser['id'],
        'landlord_name' => $landlordName,
        'landlord_phone' => $landlordPhone,
        'title' => $title,
        'address' => $address,
        'city' => $city,
        'unit_number' => $unitNumber,
        'rent_amount' => $rentAmount,
        'deposit_amount' => $depositAmount,
        'description' => $description,
        'status' => $status,
        'primary_image_url' => $uploadedImageUrl
    ]);

    $propertyId = (int)$pdo->lastInsertId();

    if ($uploadedImageUrl) {
        $imgStmt = $pdo->prepare("
            INSERT INTO property_images (property_id, image_path, caption, is_primary)
            VALUES (:property_id, :image_path, :caption, 1)
        ");
        $imgStmt->execute([
            'property_id' => $propertyId,
            'image_path' => $uploadedImageUrl,
            'caption' => $title
        ]);
    }

    audit_log($currentUser['id'], 'CREATE_PROPERTY', 'properties', $propertyId, "Created property: {$title}");

    $pdo->commit();

    send_success('Property created successfully.', [
        'id' => (string)$propertyId,
        'name' => $title,
        'address' => $address,
        'city' => $city,
        'unitNumber' => $unitNumber,
        'status' => $status,
        'rentAmount' => '₹' . number_format($rentAmount) . ' / month',
        'depositAmount' => $depositAmount,
        'description' => $description,
        'landlordName' => $landlordName,
        'landlordPhone' => $landlordPhone,
        'imageUrl' => $uploadedImageUrl ?? ''
    ], 201);
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    error_log("Failed to create property: " . $e->getMessage());
    send_error('Failed to create property.', 500);
}

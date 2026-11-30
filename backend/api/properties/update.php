<?php
// RentMate AI - Update Property API (Landlord Ownership Enforced)
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST' && $_SERVER['REQUEST_METHOD'] !== 'PUT') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$input = get_request_data();
$id = (int)($input['id'] ?? ($_GET['id'] ?? 0));
if ($id <= 0) {
    send_error('Invalid property ID.', 400);
}

$pdo = Database::getConnection();

// Verify ownership
$stmt = $pdo->prepare("SELECT id, landlord_id FROM properties WHERE id = :id LIMIT 1");
$stmt->execute(['id' => $id]);
$property = $stmt->fetch();

if (!$property) {
    send_error('Property not found.', 404);
}

if ((int)$property['landlord_id'] !== (int)$currentUser['id']) {
    send_error('Forbidden: You can only edit your own properties.', 403);
}

$title = isset($input['title']) ? trim($input['title']) : null;
$address = isset($input['address']) ? trim($input['address']) : null;
$city = isset($input['city']) ? trim($input['city']) : null;
$rentAmount = isset($input['rent_amount']) ? (float)$input['rent_amount'] : null;
$depositAmount = isset($input['deposit_amount']) ? (float)$input['deposit_amount'] : null;
$statusRaw = isset($input['status']) ? trim((string)$input['status']) : null;
if ($statusRaw === 'Available') {
    $statusRaw = 'Vacant';
}
$status = ($statusRaw !== null && in_array($statusRaw, ['Occupied', 'Vacant', 'Maintenance', 'Unlisted'], true)) ? $statusRaw : null;
$description = isset($input['description']) ? trim($input['description']) : null;
$bhk = isset($input['bhk']) ? (int)$input['bhk'] : null;
$bathrooms = isset($input['bathrooms']) ? (int)$input['bathrooms'] : null;
$areaSqFt = isset($input['area_sqft']) ? (float)$input['area_sqft'] : null;
$furnishing = isset($input['furnishing']) ? trim((string)$input['furnishing']) : null;
$parking = isset($input['parking']) ? trim((string)$input['parking']) : null;

$uploadedImageUrl = null;
$file = $_FILES['photo'] ?? $_FILES['image'] ?? null;
if ($file && is_array($file) && !empty($file['tmp_name']) && $file['error'] === UPLOAD_ERR_OK) {
    $finfo = new finfo(FILEINFO_MIME_TYPE);
    $mimeType = $finfo->file($file['tmp_name']);
    $allowedMimes = [
        'image/jpeg' => 'jpg',
        'image/jpg'  => 'jpg',
        'image/png'  => 'png',
        'image/webp' => 'webp'
    ];
    if (isset($allowedMimes[$mimeType])) {
        $uploadDir = realpath(__DIR__ . '/../../uploads/properties');
        if (!$uploadDir) {
            @mkdir(__DIR__ . '/../../uploads/properties', 0777, true);
            $uploadDir = realpath(__DIR__ . '/../../uploads/properties');
        }
        $extension = $allowedMimes[$mimeType];
        $filename = sprintf('prop_%d_%d_%s.%s', (int)$currentUser['id'], time(), bin2hex(random_bytes(4)), $extension);
        $targetPath = ($uploadDir ?: (__DIR__ . '/../../uploads/properties')) . DIRECTORY_SEPARATOR . $filename;
        if (move_uploaded_file($file['tmp_name'], $targetPath)) {
            $uploadedImageUrl = 'uploads/properties/' . $filename;
        }
    }
}

$updates = [];
$params = ['id' => $id];

if ($title !== null) { $updates[] = "title = :title"; $params['title'] = $title; }
if ($address !== null) { $updates[] = "address = :address"; $params['address'] = $address; }
if ($city !== null) { $updates[] = "city = :city"; $params['city'] = $city; }
if ($rentAmount !== null) { $updates[] = "rent_amount = :rent_amount"; $params['rent_amount'] = $rentAmount; }
if ($depositAmount !== null) { $updates[] = "deposit_amount = :deposit_amount"; $params['deposit_amount'] = $depositAmount; }
if ($status !== null) { $updates[] = "status = :status"; $params['status'] = $status; }
if ($description !== null) { $updates[] = "description = :description"; $params['description'] = $description; }
if ($bhk !== null && $bhk > 0) { $updates[] = "bhk = :bhk"; $params['bhk'] = $bhk; }
if ($bathrooms !== null && $bathrooms > 0) { $updates[] = "bathrooms = :bathrooms"; $params['bathrooms'] = $bathrooms; }
if ($areaSqFt !== null && $areaSqFt > 0) { $updates[] = "area_sqft = :area_sqft"; $params['area_sqft'] = $areaSqFt; }
if ($furnishing !== null && $furnishing !== '') { $updates[] = "furnishing = :furnishing"; $params['furnishing'] = $furnishing; }
if ($parking !== null && $parking !== '') { $updates[] = "parking = :parking"; $params['parking'] = $parking; }
if ($uploadedImageUrl !== null) { $updates[] = "primary_image_url = :primary_image_url"; $params['primary_image_url'] = $uploadedImageUrl; }

$landlordName = isset($input['landlord_name']) ? trim($input['landlord_name']) : null;
$landlordPhone = isset($input['landlord_phone']) ? trim($input['landlord_phone']) : null;

if ($landlordName !== null && $landlordName !== '') {
    $updates[] = "landlord_name = :landlord_name";
    $params['landlord_name'] = $landlordName;
}

if ($landlordPhone !== null && $landlordPhone !== '') {
    $cleanPhone = preg_replace('/[^0-9+]/', '', $landlordPhone);
    $digits = preg_replace('/[^0-9]/', '', $cleanPhone);
    if (strlen($digits) < 10 || strlen($digits) > 13) {
        send_error('Manager phone number must be a valid 10-digit mobile number.', 400);
    }
    $updates[] = "landlord_phone = :landlord_phone";
    $params['landlord_phone'] = $cleanPhone;
}

if (empty($updates)) {
    send_error('No update fields provided.', 400);
}

$sql = "UPDATE properties SET " . implode(", ", $updates) . " WHERE id = :id";
$stmt = $pdo->prepare($sql);
$stmt->execute($params);

audit_log($currentUser['id'], 'UPDATE_PROPERTY', 'properties', $id, 'Updated property details');

send_success('Property updated successfully.');


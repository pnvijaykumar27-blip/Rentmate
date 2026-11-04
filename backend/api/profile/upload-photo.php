<?php
// RentMate AI - Upload & Manage Profile Photo API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
$userId = (int)$currentUser['id'];
$pdo = Database::getConnection();

// Fetch current user details to check for existing photo
$stmt = $pdo->prepare("SELECT profile_image FROM users WHERE id = :id LIMIT 1");
$stmt->execute(['id' => $userId]);
$oldProfileImage = $stmt->fetchColumn() ?: null;

$uploadDir = realpath(__DIR__ . '/../../uploads/profiles');
if (!$uploadDir) {
    $created = @mkdir(__DIR__ . '/../../uploads/profiles', 0777, true);
    $uploadDir = realpath(__DIR__ . '/../../uploads/profiles');
}

// 1. Check for photo removal request
$input = get_request_data();
$action = strtolower(trim((string)($input['action'] ?? $_POST['action'] ?? '')));
$isRemove = ($action === 'remove') || !empty($input['remove']) || !empty($_POST['remove']);

if ($isRemove) {
    if ($oldProfileImage) {
        $oldFilePath = __DIR__ . '/../../' . ltrim($oldProfileImage, '/\\');
        if (file_exists($oldFilePath) && is_file($oldFilePath)) {
            @unlink($oldFilePath);
        }
    }

    $updateStmt = $pdo->prepare("UPDATE users SET profile_image = NULL WHERE id = :id");
    $updateStmt->execute(['id' => $userId]);

    audit_log($userId, 'PROFILE_PHOTO_REMOVED', 'users', $userId, 'Removed profile photo');

    send_success('Profile photo removed successfully.', [
        'profileImage' => '',
        'user' => [
            'id' => (string)$userId,
            'profileImage' => ''
        ]
    ]);
}

$savedRelativePath = null;

// 2. Handle Multipart Form-Data File Upload
if (isset($_FILES['photo']) || isset($_FILES['image'])) {
    $file = $_FILES['photo'] ?? $_FILES['image'];

    if ($file['error'] !== UPLOAD_ERR_OK) {
        send_error('File upload failed with error code: ' . $file['error'], 400);
    }

    $maxBytes = 10 * 1024 * 1024; // 10MB
    if ($file['size'] > $maxBytes) {
        send_error('Profile image exceeds maximum size of 10MB.', 400);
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

    $extension = $allowedMimes[$mimeType];
    $filename = sprintf('user_%d_%d_%s.%s', $userId, time(), bin2hex(random_bytes(4)), $extension);
    $targetPath = $uploadDir . DIRECTORY_SEPARATOR . $filename;

    if (!move_uploaded_file($file['tmp_name'], $targetPath)) {
        send_error('Failed to save uploaded image.', 500);
    }

    $savedRelativePath = 'uploads/profiles/' . $filename;
}
// 3. Handle Base64 Upload in JSON Body
elseif (!empty($input['image_base64']) || !empty($input['photo_base64']) || !empty($input['image'])) {
    $base64Data = (string)($input['image_base64'] ?? $input['photo_base64'] ?? $input['image']);
    
    // Extract format if data-uri
    $extension = 'jpg';
    if (preg_match('/^data:image\/(\w+);base64,/', $base64Data, $typeMatches)) {
        $base64Data = substr($base64Data, strpos($base64Data, ',') + 1);
        $type = strtolower($typeMatches[1]);
        if (in_array($type, ['jpeg', 'jpg', 'png', 'webp'])) {
            $extension = ($type === 'jpeg') ? 'jpg' : $type;
        }
    }

    $binaryData = base64_decode($base64Data);
    if ($binaryData === false || strlen($binaryData) < 10) {
        send_error('Invalid base64 image data.', 400);
    }

    $filename = sprintf('user_%d_%d_%s.%s', $userId, time(), bin2hex(random_bytes(4)), $extension);
    $targetPath = $uploadDir . DIRECTORY_SEPARATOR . $filename;

    if (file_put_contents($targetPath, $binaryData) === false) {
        send_error('Failed to write image data.', 500);
    }

    $savedRelativePath = 'uploads/profiles/' . $filename;
} else {
    send_error('No photo file or base64 image provided.', 400);
}

// Clean up previous image if different
if ($oldProfileImage && $oldProfileImage !== $savedRelativePath) {
    $oldFilePath = __DIR__ . '/../../' . ltrim($oldProfileImage, '/\\');
    if (file_exists($oldFilePath) && is_file($oldFilePath)) {
        @unlink($oldFilePath);
    }
}

// Persist path to database
$updateStmt = $pdo->prepare("UPDATE users SET profile_image = :path WHERE id = :id");
$updateStmt->execute([
    'path' => $savedRelativePath,
    'id'   => $userId
]);

audit_log($userId, 'PROFILE_PHOTO_UPDATED', 'users', $userId, 'Updated profile photo to ' . $savedRelativePath);

send_success('Profile photo updated successfully.', [
    'profileImage' => $savedRelativePath,
    'user' => [
        'id' => (string)$userId,
        'profileImage' => $savedRelativePath
    ]
]);

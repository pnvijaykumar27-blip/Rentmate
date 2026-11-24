<?php
// RentMate AI - Create Maintenance Request API (Photo Upload Supported)
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['tenant'], $currentUser);

$tenantId = (int)$currentUser['id'];
$input = get_request_data();

$title = trim($input['title'] ?? '');
$category = trim($input['category'] ?? 'Plumbing');
$description = trim($input['description'] ?? '');
$priority = ucfirst(strtolower(trim($input['priority'] ?? 'Medium')));

if (empty($title)) {
    $title = "Maintenance Issue";
}
if (empty($description)) {
    send_error('Please provide a description of the issue.', 400);
}
if (!in_array($priority, ['Low', 'Medium', 'High'], true)) {
    $priority = 'Medium';
}

$pdo = Database::getConnection();

// Look up tenant's active lease to determine property and landlord
$leaseStmt = $pdo->prepare("
    SELECT property_id, landlord_id 
    FROM leases 
    WHERE tenant_id = :tenant_id AND agreement_status = 'Active' 
    ORDER BY id DESC 
    LIMIT 1
");
$leaseStmt->execute(['tenant_id' => $tenantId]);
$lease = $leaseStmt->fetch();

if (!$lease) {
    // If no active lease, grab first property for demo continuity
    $fallbackStmt = $pdo->query("SELECT id AS property_id, landlord_id FROM properties LIMIT 1");
    $lease = $fallbackStmt->fetch();
}

$propertyId = (int)$lease['property_id'];
$landlordId = (int)$lease['landlord_id'];

// Handle Photo Upload if present in $_FILES
$uploadedImagePath = null;
$file = $_FILES['photo'] ?? $_FILES['image'] ?? null;
if ($file && is_array($file) && !empty($file['tmp_name']) && $file['error'] === UPLOAD_ERR_OK) {
    $fileTmpPath = $file['tmp_name'];
    $fileSize = $file['size'];

    $finfo = new finfo(FILEINFO_MIME_TYPE);
    $fileType = $finfo->file($fileTmpPath) ?: (function_exists('mime_content_type') ? mime_content_type($fileTmpPath) : 'image/jpeg');

    $allowedMimes = [
        'image/jpeg' => 'jpg',
        'image/jpg'  => 'jpg',
        'image/png'  => 'png',
        'image/webp' => 'webp'
    ];
    if (!isset($allowedMimes[$fileType])) {
        send_error('Invalid image format. Only JPEG, PNG, and WebP are allowed.', 400);
    }

    if ($fileSize > 10 * 1024 * 1024) { // 10MB max
        send_error('Image size exceeds 10MB limit.', 400);
    }

    $extension = $allowedMimes[$fileType];
    $safeFilename = 'maint_' . bin2hex(random_bytes(16)) . '.' . $extension;
    $uploadDir = realpath(__DIR__ . '/../../uploads/maintenance');
    if (!$uploadDir) {
        @mkdir(__DIR__ . '/../../uploads/maintenance', 0777, true);
        $uploadDir = realpath(__DIR__ . '/../../uploads/maintenance');
    }

    $destPath = ($uploadDir ?: (__DIR__ . '/../../uploads/maintenance')) . DIRECTORY_SEPARATOR . $safeFilename;
    if (move_uploaded_file($fileTmpPath, $destPath)) {
        $uploadedImagePath = 'uploads/maintenance/' . $safeFilename;
    }
}

try {
    $pdo->beginTransaction();

    // Generate strictly unique Request Code (e.g. RM-M1004, RM-M1005...)
    $maxCodeStmt = $pdo->query("SELECT request_code FROM maintenance_requests WHERE request_code LIKE 'RM-M%' ORDER BY id DESC LIMIT 1");
    $latestCode = $maxCodeStmt ? $maxCodeStmt->fetchColumn() : null;
    $lastNum = 1003;
    if ($latestCode && preg_match('/RM-M(\d+)/', (string)$latestCode, $m)) {
        $lastNum = max($lastNum, (int)$m[1]);
    }
    $requestCode = 'RM-M' . ($lastNum + 1);

    $stmt = $pdo->prepare("
        INSERT INTO maintenance_requests (request_code, property_id, tenant_id, landlord_id, title, category, description, priority, image_path, status)
        VALUES (:req_code, :property_id, :tenant_id, :landlord_id, :title, :category, :description, :priority, :image_path, 'Submitted')
    ");
    $stmt->execute([
        'req_code' => $requestCode,
        'property_id' => $propertyId,
        'tenant_id' => $tenantId,
        'landlord_id' => $landlordId,
        'title' => $title,
        'category' => $category,
        'description' => $description,
        'priority' => $priority,
        'image_path' => $uploadedImagePath
    ]);

    $requestId = (int)$pdo->lastInsertId();

    // Initial timeline record
    $updateStmt = $pdo->prepare("
        INSERT INTO maintenance_updates (request_id, status, update_note, updated_by_user_id)
        VALUES (:req_id, 'Submitted', 'Request submitted by tenant.', :user_id)
    ");
    $updateStmt->execute([
        'req_id' => $requestId,
        'user_id' => $tenantId
    ]);

    // Notify Landlord
    $notifStmt = $pdo->prepare("
        INSERT INTO notifications (user_id, title, message, type)
        VALUES (:user_id, 'New Maintenance Request', :msg, 'maintenance')
    ");
    $notifStmt->execute([
        'user_id' => $landlordId,
        'msg' => "Tenant {$currentUser['name']} submitted request: {$title} ({$category})"
    ]);

    audit_log($tenantId, 'CREATE_MAINTENANCE_REQUEST', 'maintenance_requests', $requestId, "Submitted {$requestCode}: {$title}");

    $pdo->commit();

    send_success('Maintenance request submitted successfully.', [
        'id' => $requestCode,
        'title' => $title,
        'category' => $category,
        'date' => date('j F Y'),
        'priority' => $priority,
        'status' => 'Submitted',
        'description' => $description,
        'note' => 'Your request has been received and is pending landlord review.',
        'imagePath' => $uploadedImagePath ?? ''
    ], 201);
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    error_log("Maintenance create error: " . $e->getMessage());
    send_error('Failed to submit maintenance request. Please try again.', 500);
}

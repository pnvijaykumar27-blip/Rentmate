<?php
// RentMate AI - Add Tenant & Assign Property API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$landlordId = (int)$currentUser['id'];
$input = json_decode(file_get_contents('php://input'), true) ?: $_POST;

$name = trim((string)($input['name'] ?? ''));
$phone = trim((string)($input['phone'] ?? ''));
$email = trim((string)($input['email'] ?? ''));
$propertyId = (int)($input['property_id'] ?? 0);
$monthlyRent = (float)($input['monthly_rent'] ?? 0);
$securityDeposit = (float)($input['security_deposit'] ?? 0);
$moveInDate = trim((string)($input['move_in_date'] ?? date('Y-m-d')));

// Validation
if ($name === '' || strlen($name) < 2) {
    send_error('Tenant full name is required.', 422);
}

$digits = preg_replace('/\D/', '', $phone);
if (strlen($digits) < 10 || strlen($digits) > 13) {
    send_error('Valid phone number (10 digits) is required.', 422);
}

if ($email === '' || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
    send_error('Valid email address is required.', 422);
}

if ($propertyId <= 0) {
    send_error('Please select a valid property.', 422);
}

if ($monthlyRent <= 0) {
    send_error('Monthly rent must be greater than 0.', 422);
}

if ($securityDeposit < 0) {
    send_error('Security deposit cannot be negative.', 422);
}

$parsedDate = date_create($moveInDate);
if (!$parsedDate) {
    send_error('Invalid move-in date format (expected YYYY-MM-DD).', 422);
}
$startDateSql = $parsedDate->format('Y-m-d');
$endDateSql = (clone $parsedDate)->modify('+11 months')->format('Y-m-d');

$pdo = Database::getConnection();

try {
    // 1. Verify property belongs to landlord
    $propStmt = $pdo->prepare("SELECT id, title, unit_number FROM properties WHERE id = :pid AND landlord_id = :lid LIMIT 1");
    $propStmt->execute(['pid' => $propertyId, 'lid' => $landlordId]);
    $property = $propStmt->fetch();
    if (!$property) {
        send_error('Property not found or you do not have permission to assign tenants to it.', 404);
    }

    // 2. Prevent multiple active tenants on the same property
    $activeStmt = $pdo->prepare("SELECT id FROM leases WHERE property_id = :pid AND agreement_status = 'Active' LIMIT 1");
    $activeStmt->execute(['pid' => $propertyId]);
    if ($activeStmt->fetch()) {
        send_error('This property already has an active tenant. Terminate the existing lease first.', 409);
    }

    $pdo->beginTransaction();

    // 3. Find or create tenant user account
    $userStmt = $pdo->prepare("SELECT id, role FROM users WHERE email = :email LIMIT 1");
    $userStmt->execute(['email' => $email]);
    $existingUser = $userStmt->fetch();

    if ($existingUser) {
        if ($existingUser['role'] === 'landlord') {
            $pdo->rollBack();
            send_error('This email belongs to a landlord account and cannot be assigned as a tenant.', 422);
        }
        $tenantId = (int)$existingUser['id'];
        $updUser = $pdo->prepare("UPDATE users SET name = :name, phone = :phone WHERE id = :id");
        $updUser->execute(['name' => $name, 'phone' => $phone, 'id' => $tenantId]);
    } else {
        $defaultHash = password_hash('RentMate@123', PASSWORD_BCRYPT);
        $insUser = $pdo->prepare("INSERT INTO users (name, email, phone, password_hash, role) VALUES (:name, :email, :phone, :hash, 'tenant')");
        $insUser->execute([
            'name' => $name,
            'email' => $email,
            'phone' => $phone,
            'hash' => $defaultHash
        ]);
        $tenantId = (int)$pdo->lastInsertId();
    }

    // 4. Create lease
    $leaseStmt = $pdo->prepare("
        INSERT INTO leases (property_id, tenant_id, landlord_id, start_date, end_date, rent_amount, deposit_amount, agreement_status)
        VALUES (:pid, :tid, :lid, :start_date, :end_date, :rent, :deposit, 'Active')
    ");
    $leaseStmt->execute([
        'pid' => $propertyId,
        'tid' => $tenantId,
        'lid' => $landlordId,
        'start_date' => $startDateSql,
        'end_date' => $endDateSql,
        'rent' => $monthlyRent,
        'deposit' => $securityDeposit
    ]);
    $leaseId = (int)$pdo->lastInsertId();

    // 5. Update property status to Occupied
    $updProp = $pdo->prepare("UPDATE properties SET status = 'Occupied' WHERE id = :pid");
    $updProp->execute(['pid' => $propertyId]);

    // 6. Create initial pending rent payment for the move-in month
    $dueDate = $parsedDate->format('Y-m-05');
    $pmtStmt = $pdo->prepare("
        INSERT INTO payments (lease_id, tenant_id, landlord_id, amount, due_date, payment_status)
        VALUES (:lease_id, :tid, :lid, :amount, :due_date, 'Pending')
    ");
    $pmtStmt->execute([
        'lease_id' => $leaseId,
        'tid' => $tenantId,
        'lid' => $landlordId,
        'amount' => $monthlyRent,
        'due_date' => $dueDate
    ]);

    $pdo->commit();

    send_success('Tenant added and assigned to property successfully.', [
        'id' => (string)$tenantId,
        'leaseId' => (string)$leaseId,
        'name' => $name,
        'phone' => $phone,
        'email' => $email,
        'propertyId' => (string)$propertyId,
        'propertyName' => $property['title'],
        'monthlyRent' => $monthlyRent,
        'depositAmount' => $securityDeposit,
        'joiningDate' => date('d M Y', strtotime($startDateSql)),
        'leaseEnds' => date('d M Y', strtotime($endDateSql)),
        'status' => 'Pending'
    ], 201);
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    send_error('Failed to add tenant: ' . $e->getMessage(), 500);
}

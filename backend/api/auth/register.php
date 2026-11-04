<?php
// RentMate AI - User Registration API with Strict Mobile & Password Validation
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$input = get_request_data();
$name = trim($input['name'] ?? '');
$email = strtolower(trim($input['email'] ?? ''));
$rawPhone = trim($input['phone'] ?? '');
$password = (string)($input['password'] ?? '');
$role = strtolower(trim($input['role'] ?? 'tenant'));

// Validation errors collection
$errors = [];

// 1. Name validation
if (empty($name)) {
    $errors['name'] = 'Full name is required.';
} elseif (strlen($name) < 2) {
    $errors['name'] = 'Full name must be at least 2 characters.';
}

// 2. Email validation
if (empty($email) || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
    $errors['email'] = 'A valid email address is required.';
}

// 3. Mobile Number Validation:
// - Strip any +91 country code prefix if sent
// - Accept numeric digits only (0–9)
// - Require exactly 10 digits before registration
$phoneCandidate = $rawPhone;
if (str_starts_with($phoneCandidate, '+91')) {
    $phoneCandidate = substr($phoneCandidate, 3);
}
$phoneDigits = preg_replace('/[^0-9]/', '', $phoneCandidate);
if (str_starts_with($phoneDigits, '91') && strlen($phoneDigits) === 12) {
    $phoneDigits = substr($phoneDigits, 2);
}

if (empty($phoneDigits)) {
    $errors['phone'] = 'Mobile number is required.';
} elseif (strlen($phoneDigits) !== 10) {
    $errors['phone'] = 'Mobile number must be exactly 10 numeric digits (0-9).';
} else {
    $phone = $phoneDigits;
}

// 4. Password Validation:
// - Minimum 8 characters.
// - At least one uppercase letter (A-Z).
// - At least one lowercase letter (a-z).
// - At least one numeric digit (0-9).
// - At least one special character.
$pwdErrors = [];
if (strlen($password) < 8) {
    $pwdErrors[] = 'at least 8 characters';
}
if (!preg_match('/[A-Z]/', $password)) {
    $pwdErrors[] = 'at least one uppercase letter (A-Z)';
}
if (!preg_match('/[a-z]/', $password)) {
    $pwdErrors[] = 'at least one lowercase letter (a-z)';
}
if (!preg_match('/[0-9]/', $password)) {
    $pwdErrors[] = 'at least one numeric digit (0-9)';
}
if (!preg_match('/[^a-zA-Z0-9]/', $password)) {
    $pwdErrors[] = 'at least one special character (!@#$%^&*...)';
}

if (!empty($pwdErrors)) {
    $errors['password'] = 'Password must contain ' . implode(', ', $pwdErrors) . '.';
}

// 5. Role validation
if (!in_array($role, ['tenant', 'landlord'], true)) {
    $errors['role'] = 'Role must be either "tenant" or "landlord".';
}

if (!empty($errors)) {
    send_error('Validation failed: ' . implode(' ', $errors), 422, $errors);
}

$pdo = Database::getConnection();

// Check duplicate email
$stmt = $pdo->prepare("SELECT id FROM users WHERE email = :email LIMIT 1");
$stmt->execute(['email' => $email]);
if ($stmt->fetch()) {
    send_error('An account with this email address already exists.', 409);
}

// Prevent duplicate mobile number registration (checks exact digits and legacy variants)
$phoneStmt = $pdo->prepare("
    SELECT id FROM users 
    WHERE phone = :phone 
       OR REPLACE(REPLACE(REPLACE(phone, '+91', ''), ' ', ''), '-', '') = :digits
    LIMIT 1
");
$phoneStmt->execute(['phone' => $phone, 'digits' => $phone]);
if ($phoneStmt->fetch()) {
    send_error('An account with this mobile number already exists.', 409);
}

// Hash password securely using PHP password_hash (never plain-text, never log passwords)
$passwordHash = password_hash($password, PASSWORD_BCRYPT, ['cost' => 10]);

try {
    $stmt = $pdo->prepare("
        INSERT INTO users (name, email, phone, password_hash, role, account_status)
        VALUES (:name, :email, :phone, :hash, :role, 'active')
    ");
    $stmt->execute([
        'name' => $name,
        'email' => $email,
        'phone' => $phone,
        'hash' => $passwordHash,
        'role' => $role
    ]);

    $userId = (int)$pdo->lastInsertId();
    $token = issue_token($userId, $_SERVER['HTTP_USER_AGENT'] ?? 'Android Client');

    audit_log($userId, 'USER_REGISTER', 'users', $userId, "Registered as {$role}");

    send_success('Registration successful.', [
        'token' => $token,
        'user' => [
            'id' => (string)$userId,
            'name' => $name,
            'email' => $email,
            'phone' => $phone,
            'role' => strtoupper($role),
            'propertyName' => '',
            'unitDetails' => '',
            'monthlyRent' => '',
            'leaseEnds' => '',
            'landlordName' => ''
        ]
    ], 201);
} catch (PDOException $e) {
    if ($e->getCode() === '23000' || str_contains($e->getMessage(), 'Duplicate entry')) {
        send_error('An account with this email address or mobile number already exists.', 409);
    }
    send_error('Database error during registration: ' . $e->getMessage(), 500);
} catch (Exception $e) {
    send_error('An unexpected error occurred during registration. Please try again.', 500);
}

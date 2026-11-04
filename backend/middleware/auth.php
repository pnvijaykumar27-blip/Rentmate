<?php
// RentMate AI - Authentication & Authorization Middleware
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';
require_once __DIR__ . '/../config/cors.php';

/**
 * Extracts Bearer token from multiple server and header sources:
 * 1. $_SERVER['HTTP_AUTHORIZATION']
 * 2. $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] (Apache mod_rewrite)
 * 3. $_SERVER['HTTP_X_AUTHORIZATION'] / $_SERVER['HTTP_X_BEARER_TOKEN']
 * 4. getallheaders() (case-insensitive)
 * 5. apache_request_headers() (case-insensitive)
 * 6. JSON body 'token' or $_POST['token'] or $_GET['token']
 */
function get_bearer_token(): ?string {
    $rawHeader = null;

    // 1. Direct server environment variables
    if (!empty($_SERVER['HTTP_AUTHORIZATION'])) {
        $rawHeader = trim((string)$_SERVER['HTTP_AUTHORIZATION']);
    } elseif (!empty($_SERVER['REDIRECT_HTTP_AUTHORIZATION'])) {
        $rawHeader = trim((string)$_SERVER['REDIRECT_HTTP_AUTHORIZATION']);
    } elseif (!empty($_SERVER['HTTP_X_AUTHORIZATION'])) {
        $rawHeader = trim((string)$_SERVER['HTTP_X_AUTHORIZATION']);
    } elseif (!empty($_SERVER['HTTP_X_BEARER_TOKEN'])) {
        $rawHeader = trim((string)$_SERVER['HTTP_X_BEARER_TOKEN']);
    } elseif (!empty($_SERVER['Authorization'])) {
        $rawHeader = trim((string)$_SERVER['Authorization']);
    }

    // 2. getallheaders() / apache_request_headers() inspection
    if (empty($rawHeader)) {
        $headers = [];
        if (function_exists('getallheaders')) {
            $headers = getallheaders() ?: [];
        } elseif (function_exists('apache_request_headers')) {
            $headers = apache_request_headers() ?: [];
        }

        if (is_array($headers) && !empty($headers)) {
            $normalized = [];
            foreach ($headers as $k => $v) {
                $normalized[strtolower((string)$k)] = trim((string)$v);
            }
            if (!empty($normalized['authorization'])) {
                $rawHeader = $normalized['authorization'];
            } elseif (!empty($normalized['x-authorization'])) {
                $rawHeader = $normalized['x-authorization'];
            } elseif (!empty($normalized['x-bearer-token'])) {
                $rawHeader = $normalized['x-bearer-token'];
            }
        }
    }

    // 3. Fallback: Check request body or query parameter
    if (empty($rawHeader)) {
        if (!empty($_GET['token'])) {
            return trim((string)$_GET['token'], " \t\n\r\0\x0B\"'");
        }
        if (!empty($_POST['token'])) {
            return trim((string)$_POST['token'], " \t\n\r\0\x0B\"'");
        }
        $rawBody = @file_get_contents('php://input');
        if (!empty($rawBody)) {
            $json = json_decode($rawBody, true);
            if (is_array($json) && !empty($json['token'])) {
                return trim((string)$json['token'], " \t\n\r\0\x0B\"'");
            }
        }
    }

    // 4. Parse token out of 'Bearer <token>' or accept raw 64-character token
    if (!empty($rawHeader)) {
        if (preg_match('/Bearer\s+(\S+)/i', $rawHeader, $matches)) {
            return trim($matches[1], " \t\n\r\0\x0B\"'");
        }
        $trimmed = trim($rawHeader, " \t\n\r\0\x0B\"'");
        if (preg_match('/^[a-f0-9]{64}$/i', $trimmed)) {
            return $trimmed;
        }
    }

    return null;
}

/**
 * Validates Bearer token and returns authenticated user array
 */
function require_auth(): array {
    $token = get_bearer_token();
    if (!$token) {
        send_error('Authentication token required. Please log in.', 401);
    }

    $tokenHash = hash('sha256', $token);
    $pdo = Database::getConnection();

    $stmt = $pdo->prepare("
        SELECT t.id AS token_id, t.user_id, t.expires_at, t.revoked,
               u.id, u.name, u.email, u.phone, u.role, u.account_status, u.created_at
        FROM user_tokens t
        INNER JOIN users u ON t.user_id = u.id
        WHERE t.token_hash = :hash
        LIMIT 1
    ");
    $stmt->execute(['hash' => $tokenHash]);
    $authRecord = $stmt->fetch();

    if (!$authRecord) {
        send_error('Invalid or expired authentication token.', 401);
    }

    if ($authRecord['revoked'] == 1) {
        send_error('Token has been revoked. Please log in again.', 401);
    }

    if (strtotime($authRecord['expires_at']) < time()) {
        send_error('Authentication token has expired. Please log in again.', 401);
    }

    if ($authRecord['account_status'] !== 'active') {
        send_error('User account is inactive or suspended.', 403);
    }

    // Attach token id for easy logout/revocation
    return [
        'id' => (int)$authRecord['id'],
        'name' => $authRecord['name'],
        'email' => $authRecord['email'],
        'phone' => $authRecord['phone'],
        'role' => strtolower($authRecord['role']),
        'token_id' => (int)$authRecord['token_id'],
        'raw_token' => $token
    ];
}

/**
 * Enforces role restriction (e.g. ['landlord'] or ['tenant'])
 */
function require_role(array $allowedRoles, array $currentUser): void {
    if (!in_array(strtolower($currentUser['role']), array_map('strtolower', $allowedRoles), true)) {
        send_error('Forbidden: You do not have permission to access this resource.', 403);
    }
}

/**
 * Log audit events for security and compliance
 */
function audit_log(?int $userId, string $action, string $entityType, ?int $entityId = null, ?string $details = null): void {
    try {
        $pdo = Database::getConnection();
        $ip = $_SERVER['REMOTE_ADDR'] ?? null;
        $stmt = $pdo->prepare("
            INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address)
            VALUES (:user_id, :action, :entity_type, :entity_id, :details, :ip)
        ");
        $stmt->execute([
            'user_id' => $userId,
            'action' => $action,
            'entity_type' => $entityType,
            'entity_id' => $entityId,
            'details' => $details,
            'ip' => $ip
        ]);
    } catch (Exception $e) {
        // Suppress audit logging failures so business logic continues
        error_log("Audit log failure: " . $e->getMessage());
    }
}

/**
 * Issue and persist a new Bearer token for user
 */
function issue_token(int $userId, string $deviceInfo = 'Android Client', int $validDays = 30): string {
    $rawToken = bin2hex(random_bytes(32)); // 64-char crypto secure random token
    $tokenHash = hash('sha256', $rawToken);
    $expiresAt = date('Y-m-d H:i:s', time() + ($validDays * 86400));

    $pdo = Database::getConnection();
    $stmt = $pdo->prepare("
        INSERT INTO user_tokens (user_id, token_hash, device_info, expires_at, revoked)
        VALUES (:user_id, :token_hash, :device_info, :expires_at, 0)
    ");
    $stmt->execute([
        'user_id' => $userId,
        'token_hash' => $tokenHash,
        'device_info' => $deviceInfo,
        'expires_at' => $expiresAt
    ]);

    return $rawToken;
}


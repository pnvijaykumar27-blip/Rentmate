<?php
// RentMate AI - CORS & Common API Helpers
declare(strict_types=1);

// Set CORS headers safely if not already sent
if (!headers_sent()) {
    $origin = $_SERVER['HTTP_ORIGIN'] ?? '*';
    header("Access-Control-Allow-Origin: {$origin}");
    header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
    header("Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With, X-Authorization, X-Bearer-Token");
    header("Access-Control-Allow-Credentials: true");
    header("Content-Type: application/json; charset=UTF-8");
}

// Handle preflight OPTIONS request
if (($_SERVER['REQUEST_METHOD'] ?? '') === 'OPTIONS') {
    if (!headers_sent()) {
        http_response_code(204);
    }
    exit;
}

/**
 * Return JSON response and terminate script
 */
function send_json(int $statusCode, array $data): void {
    if (!headers_sent()) {
        http_response_code($statusCode);
    }
    echo json_encode($data, JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE);
    exit;
}

/**
 * Convenience success helper
 */
function send_success(string $message = 'Success', $data = null, int $statusCode = 200): void {
    $payload = [
        'status' => 'success',
        'message' => $message
    ];
    if ($data !== null) {
        $payload['data'] = $data;
    }
    send_json($statusCode, $payload);
}

/**
 * Convenience error helper
 */
function send_error(string $message, int $statusCode = 400, $errors = null): void {
    $payload = [
        'status' => 'error',
        'message' => $message
    ];
    if ($errors !== null) {
        $payload['errors'] = $errors;
    }
    send_json($statusCode, $payload);
}

/**
 * Parse incoming JSON body or $_POST
 */
function get_request_data(): array {
    $data = [];
    $raw = file_get_contents('php://input');
    if (!empty($raw)) {
        // Strip UTF-8 BOM if present
        $raw = preg_replace('/^\xEF\xBB\xBF/', '', trim($raw));
        $json = json_decode($raw, true);
        if (is_array($json) && json_last_error() === JSON_ERROR_NONE) {
            $data = $json;
        }
    }
    if (!empty($_POST)) {
        $data = array_merge($data, $_POST);
    }
    return $data;
}

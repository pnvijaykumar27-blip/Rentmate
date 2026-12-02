<?php
// RentMate AI - Reusable Tamil Nadu Locations API (Dependent Dropdowns & Autocomplete)
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$action = trim((string)($_GET['action'] ?? ''));
$state = trim((string)($_GET['state'] ?? 'Tamil Nadu'));
$district = trim((string)($_GET['district'] ?? ''));
$city = trim((string)($_GET['city'] ?? ''));
$q = trim((string)($_GET['q'] ?? ''));

$pdo = Database::getConnection();

if ($q !== '') {
    $stmt = $pdo->prepare("
        SELECT id, state, district, city, locality
        FROM locations
        WHERE state = :state
          AND (locality LIKE :q OR city LIKE :q OR district LIKE :q)
        ORDER BY
            CASE WHEN locality LIKE :prefix THEN 0 WHEN city LIKE :prefix THEN 1 ELSE 2 END,
            district ASC, city ASC, locality ASC
        LIMIT 30
    ");
    $stmt->execute([
        'state' => $state,
        'q' => '%' . $q . '%',
        'prefix' => $q . '%'
    ]);
    $rows = $stmt->fetchAll();
    send_success('Locations matched.', ['items' => $rows]);
}

switch ($action) {
    case 'states':
        $stmt = $pdo->query("SELECT DISTINCT state FROM locations ORDER BY state ASC");
        send_success('States retrieved.', ['values' => $stmt->fetchAll(PDO::FETCH_COLUMN)]);
        break;

    case 'districts':
        $stmt = $pdo->prepare("SELECT DISTINCT district FROM locations WHERE state = :state ORDER BY district ASC");
        $stmt->execute(['state' => $state]);
        send_success('Districts retrieved.', ['values' => $stmt->fetchAll(PDO::FETCH_COLUMN)]);
        break;

    case 'cities':
        if ($district === '') {
            $stmt = $pdo->prepare("SELECT DISTINCT city FROM locations WHERE state = :state ORDER BY city ASC");
            $stmt->execute(['state' => $state]);
        } else {
            $stmt = $pdo->prepare("SELECT DISTINCT city FROM locations WHERE state = :state AND district = :district ORDER BY city ASC");
            $stmt->execute(['state' => $state, 'district' => $district]);
        }
        send_success('Cities retrieved.', ['values' => $stmt->fetchAll(PDO::FETCH_COLUMN)]);
        break;

    case 'localities':
        if ($city !== '') {
            $stmt = $pdo->prepare("SELECT DISTINCT locality FROM locations WHERE state = :state AND city = :city AND locality != '' ORDER BY locality ASC");
            $stmt->execute(['state' => $state, 'city' => $city]);
        } elseif ($district !== '') {
            $stmt = $pdo->prepare("SELECT DISTINCT locality FROM locations WHERE state = :state AND district = :district AND locality != '' ORDER BY locality ASC");
            $stmt->execute(['state' => $state, 'district' => $district]);
        } else {
            $stmt = $pdo->prepare("SELECT DISTINCT locality FROM locations WHERE state = :state AND locality != '' ORDER BY locality ASC LIMIT 100");
            $stmt->execute(['state' => $state]);
        }
        send_success('Localities retrieved.', ['values' => $stmt->fetchAll(PDO::FETCH_COLUMN)]);
        break;

    default:
        $stmt = $pdo->prepare("SELECT id, state, district, city, locality FROM locations WHERE state = :state ORDER BY district ASC, city ASC, locality ASC");
        $stmt->execute(['state' => $state]);
        send_success('All locations retrieved.', ['items' => $stmt->fetchAll()]);
}

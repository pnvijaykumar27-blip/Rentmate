<?php
// RentMate AI - Location Autocomplete & Popular Locations API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    send_error('Method Not Allowed', 405);
}

$q = trim((string)($_GET['q'] ?? ''));

$knownLocations = [
    ['name' => 'Chennai', 'city' => 'Tamil Nadu', 'lat' => 13.0827, 'lng' => 80.2707],
    ['name' => 'Poonamallee', 'city' => 'Chennai', 'lat' => 13.0473, 'lng' => 80.0945],
    ['name' => 'T. Nagar', 'city' => 'Chennai', 'lat' => 13.0418, 'lng' => 80.2341],
    ['name' => 'Anna Nagar', 'city' => 'Chennai', 'lat' => 13.0850, 'lng' => 80.2101],
    ['name' => 'West Tambaram', 'city' => 'Chennai', 'lat' => 12.9249, 'lng' => 80.1000],
    ['name' => 'Tambaram', 'city' => 'Chennai', 'lat' => 12.9249, 'lng' => 80.1275],
    ['name' => 'Avadi', 'city' => 'Chennai', 'lat' => 13.1067, 'lng' => 80.0970],
    ['name' => 'Porur', 'city' => 'Chennai', 'lat' => 13.0382, 'lng' => 80.1565],
    ['name' => 'Velachery', 'city' => 'Chennai', 'lat' => 12.9815, 'lng' => 80.2180],
    ['name' => 'Ambattur', 'city' => 'Chennai', 'lat' => 13.1143, 'lng' => 80.1548],
    ['name' => 'Guindy', 'city' => 'Chennai', 'lat' => 13.0067, 'lng' => 80.2206],
];

$pdo = Database::getConnection();

$results = [];
foreach ($knownLocations as $loc) {
    if ($q !== '' && stripos($loc['name'], $q) === false && stripos($loc['city'], $q) === false) {
        continue;
    }
    $stmt = $pdo->prepare("SELECT COUNT(*) FROM properties WHERE address LIKE :q OR city LIKE :q");
    $stmt->execute(['q' => '%' . $loc['name'] . '%']);
    $count = (int)$stmt->fetchColumn();
    $loc['propertyCount'] = $count;
    $results[] = $loc;
}

send_success('Locations retrieved.', [
    'locations' => $results
]);

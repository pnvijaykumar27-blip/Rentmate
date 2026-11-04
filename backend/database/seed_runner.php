<?php
// RentMate AI - Database Schema and Seed Runner
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';

try {
    $pdo = Database::getConnection();

    echo "1. Applying schema.sql...\n";
    $schemaSql = file_get_contents(__DIR__ . '/schema.sql');
    $pdo->exec($schemaSql);
    echo " Schema applied successfully.\n";

    echo "2. Applying seed.sql...\n";
    $seedSql = file_get_contents(__DIR__ . '/seed.sql');
    $pdo->exec($seedSql);
    echo " Seed data imported successfully.\n";

    // Verify
    $userCount = $pdo->query("SELECT COUNT(*) FROM users")->fetchColumn();
    $propCount = $pdo->query("SELECT COUNT(*) FROM properties")->fetchColumn();
    $leaseCount = $pdo->query("SELECT COUNT(*) FROM leases")->fetchColumn();
    $payCount = $pdo->query("SELECT COUNT(*) FROM payments")->fetchColumn();
    $maintCount = $pdo->query("SELECT COUNT(*) FROM maintenance_requests")->fetchColumn();

    echo "\n=== Database Verification ===\n";
    echo " Users: {$userCount}\n";
    echo " Properties: {$propCount}\n";
    echo " Leases: {$leaseCount}\n";
    echo " Payments: {$payCount}\n";
    echo " Maintenance Requests: {$maintCount}\n";
    echo "Database is healthy and fully seeded!\n";
} catch (Throwable $e) {
    echo "Database initialization error: " . $e->getMessage() . "\n";
    exit(1);
}


<?php
// RentMate AI - Safe Duplicate Data Audit & Cleanup Tool
declare(strict_types=1);

require_once __DIR__ . '/../config/database.php';

$pdo = Database::getConnection();
$isConfirmed = (in_array('--confirm', $argv ?? [], true) || (isset($_GET['confirm']) && $_GET['confirm'] === 'true'));
$backupDir = __DIR__ . '/backups';

if (!is_dir($backupDir)) {
    mkdir($backupDir, 0755, true);
}

echo "=== RENTMATE AI DUPLICATE DATA AUDIT ===\n\n";

$duplicatesFound = false;

// 1. Audit Users by Email
echo "[1] Checking Users for duplicate emails...\n";
$stmt = $pdo->query("
    SELECT email, COUNT(*) as cnt, GROUP_CONCAT(id ORDER BY id ASC) as ids
    FROM users
    GROUP BY email
    HAVING cnt > 1
");
$dupUsers = $stmt->fetchAll();
if (!empty($dupUsers)) {
    $duplicatesFound = true;
    echo "  Found duplicate user emails:\n";
    foreach ($dupUsers as $d) {
        echo "   - {$d['email']} appears {$d['cnt']} times (IDs: {$d['ids']})\n";
    }
} else {
    echo "  No duplicate user emails found.\n";
}

// 2. Audit Properties
echo "\n[2] Checking Properties for duplicate title/address under same landlord...\n";
$stmt = $pdo->query("
    SELECT landlord_id, address, COUNT(*) as cnt, GROUP_CONCAT(id ORDER BY id ASC) as ids
    FROM properties
    GROUP BY landlord_id, address
    HAVING cnt > 1
");
$dupProps = $stmt->fetchAll();
if (!empty($dupProps)) {
    $duplicatesFound = true;
    echo "  Found duplicate properties:\n";
    foreach ($dupProps as $d) {
        echo "   - Address: '{$d['address']}' under landlord {$d['landlord_id']} appears {$d['cnt']} times (IDs: {$d['ids']})\n";
    }
} else {
    echo "  No duplicate properties found.\n";
}

// 3. Audit Payments
echo "\n[3] Checking Payments for duplicate lease and due date...\n";
$stmt = $pdo->query("
    SELECT lease_id, due_date, COUNT(*) as cnt, GROUP_CONCAT(id ORDER BY id ASC) as ids
    FROM payments
    GROUP BY lease_id, due_date
    HAVING cnt > 1
");
$dupPayments = $stmt->fetchAll();
if (!empty($dupPayments)) {
    $duplicatesFound = true;
    echo "  Found duplicate payments:\n";
    foreach ($dupPayments as $d) {
        echo "   - Lease {$d['lease_id']} on due date {$d['due_date']} appears {$d['cnt']} times (IDs: {$d['ids']})\n";
    }
} else {
    echo "  No duplicate payments found.\n";
}

// 4. Audit Expired / Redundant Tokens
echo "\n[4] Checking Stale/Expired User Tokens...\n";
$staleTokensCount = (int)$pdo->query("
    SELECT COUNT(*) 
    FROM user_tokens 
    WHERE revoked = 1 OR expires_at < NOW()
")->fetchColumn();
echo "  Found {$staleTokensCount} expired or revoked tokens.\n";

// Action
if (!$duplicatesFound && $staleTokensCount === 0) {
    echo "\nDatabase is clean! No duplicates or stale records to remove.\n";
    exit(0);
}

if (!$isConfirmed) {
    echo "\n[DRY RUN MODE] Duplicates detected or stale records exist.\n";
    echo "To safely back up affected records and perform cleanup, run with --confirm:\n";
    echo "   php backend/database/cleanup_duplicates.php --confirm\n";
    exit(0);
}

// Perform Backup before cleanup
$timestamp = date('Ymd_His');
$backupFile = "{$backupDir}/cleanup_backup_{$timestamp}.json";

$backupData = [
    'timestamp' => $timestamp,
    'duplicate_users' => $dupUsers,
    'duplicate_properties' => $dupProps,
    'duplicate_payments' => $dupPayments,
];

file_put_contents($backupFile, json_encode($backupData, JSON_PRETTY_PRINT));
echo "\n Backup saved to: {$backupFile}\n";

// Cleanup duplicate users (keep lowest ID)
$pdo->beginTransaction();
try {
    foreach ($dupUsers as $d) {
        $ids = explode(',', $d['ids']);
        $keepId = (int)array_shift($ids);
        $delPlaceholders = implode(',', array_fill(0, count($ids), '?'));
        $delStmt = $pdo->prepare("DELETE FROM users WHERE id IN ({$delPlaceholders})");
        $delStmt->execute($ids);
        echo "  Deduplicated user {$d['email']}: Kept ID {$keepId}, removed IDs: " . implode(', ', $ids) . "\n";
    }

    // Cleanup expired tokens
    if ($staleTokensCount > 0) {
        $delTok = $pdo->prepare("DELETE FROM user_tokens WHERE revoked = 1 OR expires_at < NOW()");
        $delTok->execute();
        echo "  Cleaned up {$staleTokensCount} expired/revoked tokens.\n";
    }

    $pdo->commit();
    echo "\nCleanup successfully completed!\n";
} catch (Throwable $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    echo "Cleanup failed: " . $e->getMessage() . "\n";
    exit(1);
}


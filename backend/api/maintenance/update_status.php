<?php
// RentMate AI - Update Maintenance Request Status API
declare(strict_types=1);

require_once __DIR__ . '/../../config/database.php';
require_once __DIR__ . '/../../config/cors.php';
require_once __DIR__ . '/../../middleware/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    send_error('Method Not Allowed', 405);
}

$currentUser = require_auth();
require_role(['landlord'], $currentUser);

$input = get_request_data();
$code = trim($input['code'] ?? ($input['id'] ?? ''));
$status = trim($input['status'] ?? '');
$note = trim($input['note'] ?? '');

$validStatuses = ['Submitted', 'Acknowledged', 'Repair Scheduled', 'Visit & Resolution', 'Completed'];
if (!in_array($status, $validStatuses, true)) {
    send_error('Invalid status. Allowed values: ' . implode(', ', $validStatuses), 400);
}

$pdo = Database::getConnection();

$stmt = $pdo->prepare("
    SELECT m.*, t.name AS tenant_name
    FROM maintenance_requests m
    INNER JOIN users t ON m.tenant_id = t.id
    WHERE (m.request_code = :code OR m.id = :id) AND m.landlord_id = :landlord_id
    LIMIT 1
");
$stmt->execute(['code' => $code, 'id' => (int)$code, 'landlord_id' => $currentUser['id']]);
$req = $stmt->fetch();

if (!$req) {
    send_error('Maintenance request not found or not owned by you.', 404);
}

try {
    $pdo->beginTransaction();

    $defaultNote = "Status updated to {$status}.";
    $finalNote = !empty($note) ? $note : $defaultNote;

    // Update request
    $updateStmt = $pdo->prepare("
        UPDATE maintenance_requests 
        SET status = :status, note = :note 
        WHERE id = :id
    ");
    $updateStmt->execute([
        'status' => $status,
        'note' => $finalNote,
        'id' => $req['id']
    ]);

    // Record in maintenance_updates history
    $histStmt = $pdo->prepare("
        INSERT INTO maintenance_updates (request_id, status, update_note, updated_by_user_id)
        VALUES (:req_id, :status, :note, :user_id)
    ");
    $histStmt->execute([
        'req_id' => $req['id'],
        'status' => $status,
        'note' => $finalNote,
        'user_id' => $currentUser['id']
    ]);

    // Notify Tenant
    $notifStmt = $pdo->prepare("
        INSERT INTO notifications (user_id, title, message, type)
        VALUES (:user_id, 'Maintenance Status Update', :msg, 'maintenance')
    ");
    $notifStmt->execute([
        'user_id' => $req['tenant_id'],
        'msg' => "Your maintenance request {$req['request_code']} is now {$status}."
    ]);

    audit_log($currentUser['id'], 'UPDATE_MAINTENANCE_STATUS', 'maintenance_requests', (int)$req['id'], "Status changed to {$status}");

    $pdo->commit();

    send_success('Maintenance request status updated.', [
        'id' => $req['request_code'],
        'status' => $status,
        'note' => $finalNote
    ]);
} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    send_error('Failed to update status.', 500);
}


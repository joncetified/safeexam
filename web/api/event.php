<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

$data = request_data();
$sessionId = isset($data['session_id']) ? (int)$data['session_id'] : null;
$studentName = trim((string)($data['student_name'] ?? ''));
$type = trim((string)($data['type'] ?? ''));
$message = trim((string)($data['message'] ?? ''));

if ($studentName === '' || $type === '' || $message === '') {
    json_response([
        'success' => false,
        'message' => 'Data log keamanan tidak lengkap.',
    ], 422);
}

$stmt = db()->prepare(
    'INSERT INTO security_events (session_id, student_name, event_type, message) VALUES (?, ?, ?, ?)'
);
$stmt->execute([$sessionId ?: null, $studentName, $type, $message]);

json_response([
    'success' => true,
    'message' => 'Log keamanan tersimpan.',
]);

<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

$data = request_data();
$studentName = trim((string)($data['student_name'] ?? ''));
$examCode = trim((string)($data['exam_code'] ?? ''));

if ($studentName === '' || $examCode === '') {
    json_response([
        'success' => false,
        'message' => 'Nama siswa dan kode ujian wajib diisi.',
    ], 422);
}

$pdo = db();
$codeStmt = $pdo->prepare(
    'SELECT code, exam_title, exam_url FROM exam_codes WHERE code = ? AND is_active = 1 LIMIT 1'
);
$codeStmt->execute([$examCode]);
$exam = $codeStmt->fetch();

if (!$exam) {
    json_response([
        'success' => false,
        'message' => 'Kode ujian tidak aktif. Minta kode terbaru dari pengawas.',
    ], 401);
}

$examTitle = trim((string)$exam['exam_title']) !== ''
    ? (string)$exam['exam_title']
    : 'CBT Exambro - Sesi Ujian Sekolah';
$examUrl = trim((string)$exam['exam_url']) !== ''
    ? (string)$exam['exam_url']
    : DEFAULT_EXAM_URL;

$sessionStmt = $pdo->prepare(
    'INSERT INTO exam_sessions (student_name, exam_code, exam_title, exam_url) VALUES (?, ?, ?, ?)'
);
$sessionStmt->execute([
    $studentName,
    $exam['code'],
    $examTitle,
    $examUrl,
]);

$sessionId = (int)$pdo->lastInsertId();
$eventStmt = $pdo->prepare(
    'INSERT INTO security_events (session_id, student_name, event_type, message) VALUES (?, ?, ?, ?)'
);
$eventStmt->execute([
    $sessionId,
    $studentName,
    'SESSION_START',
    $studentName . ' masuk ke sesi ujian.',
]);

json_response([
    'success' => true,
    'message' => 'Sesi ujian dimulai.',
    'session_id' => $sessionId,
    'student_name' => $studentName,
    'exam_code' => $exam['code'],
    'exam_title' => $examTitle,
    'exam_url' => $examUrl,
    'started_at' => date('Y-m-d H:i:s'),
]);

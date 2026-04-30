<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

$data = request_data();
$sessionId = (int)($data['session_id'] ?? 0);
$exitCode = trim((string)($data['exit_code'] ?? ''));

if ($sessionId <= 0 || $exitCode === '') {
    json_response([
        'success' => false,
        'message' => 'Kode keluar wajib diisi.',
    ], 422);
}

$pdo = db();
$sessionStmt = $pdo->prepare(
    'SELECT id, student_name, exam_code FROM exam_sessions WHERE id = ? AND status = "ACTIVE" LIMIT 1'
);
$sessionStmt->execute([$sessionId]);
$session = $sessionStmt->fetch();

if (!$session) {
    json_response([
        'success' => false,
        'message' => 'Sesi ujian tidak aktif.',
    ], 404);
}

$codeStmt = $pdo->prepare('SELECT exit_code FROM exam_codes WHERE code = ? LIMIT 1');
$codeStmt->execute([$session['exam_code']]);
$examCode = $codeStmt->fetch();

if (!$examCode || !hash_equals((string)$examCode['exit_code'], $exitCode)) {
    $eventStmt = $pdo->prepare(
        'INSERT INTO security_events (session_id, student_name, event_type, message) VALUES (?, ?, ?, ?)'
    );
    $eventStmt->execute([
        $sessionId,
        $session['student_name'],
        'EXIT_DENIED',
        $session['student_name'] . ' memasukkan kode keluar yang salah.',
    ]);

    json_response([
        'success' => false,
        'message' => 'Kode keluar salah. Minta kode dari pengawas.',
    ], 401);
}

$finishStmt = $pdo->prepare(
    'UPDATE exam_sessions SET status = "FINISHED", ended_at = NOW() WHERE id = ?'
);
$finishStmt->execute([$sessionId]);

$eventStmt = $pdo->prepare(
    'INSERT INTO security_events (session_id, student_name, event_type, message) VALUES (?, ?, ?, ?)'
);
$eventStmt->execute([
    $sessionId,
    $session['student_name'],
    'SESSION_END',
    $session['student_name'] . ' keluar dari sesi ujian.',
]);

json_response([
    'success' => true,
    'message' => 'Kode keluar diterima.',
]);

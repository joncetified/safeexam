<?php
declare(strict_types=1);

require_once __DIR__ . '/db.php';

$pdo = db();

$summary = [
    'activeSessions' => (int)$pdo->query('SELECT COUNT(*) FROM exam_sessions WHERE status = "ACTIVE"')->fetchColumn(),
    'suspiciousStudents' => (int)$pdo->query(
        'SELECT COUNT(DISTINCT student_name) FROM security_events WHERE event_type IN ("APP_LEAVE_ATTEMPT", "WINDOW_FOCUS_LOST", "SCREEN_OFF", "BACK_BLOCKED", "EXIT_DENIED")'
    )->fetchColumn(),
    'connectedDevices' => (int)$pdo->query('SELECT COUNT(*) FROM exam_sessions WHERE status = "ACTIVE"')->fetchColumn(),
    'systemReady' => (int)$pdo->query('SELECT COUNT(*) FROM system_checks WHERE status IN ("Normal", "OK", "Stabil")')->fetchColumn(),
];

$systemChecks = $pdo->query(
    'SELECT title, target, status, note FROM system_checks ORDER BY updated_at DESC'
)->fetchAll();

$alerts = $pdo->query(
    'SELECT student_name, event_type, message, recorded_at
     FROM security_events
     WHERE event_type IN ("APP_LEAVE_ATTEMPT", "WINDOW_FOCUS_LOST", "SCREEN_OFF", "BACK_BLOCKED", "EXIT_DENIED")
     ORDER BY recorded_at DESC
     LIMIT 50'
)->fetchAll();

$sessions = $pdo->query(
    'SELECT student_name, exam_title, status, started_at
     FROM exam_sessions
     ORDER BY started_at DESC
     LIMIT 100'
)->fetchAll();

json_response([
    'success' => true,
    'summary' => $summary,
    'systemChecks' => $systemChecks,
    'studentAlerts' => $alerts,
    'studentSessions' => $sessions,
    'examRooms' => [],
]);

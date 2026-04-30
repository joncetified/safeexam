package com.example.elearning.data.model

enum class PortalDestination {
    PORTAL,
    COURSES,
    ASSIGNMENTS,
    CALENDAR,
    MESSAGES,
    PROFILE,
}

data class LoginResult(
    val success: Boolean,
    val message: String,
)

data class ExamSession(
    val sessionId: Int,
    val studentName: String,
    val examCode: String,
    val examTitle: String,
    val examUrl: String,
    val startedAt: String,
)

data class SecurityEvent(
    val studentName: String,
    val type: String,
    val message: String,
    val recordedAt: String,
)

data class UserProfile(
    val fullName: String,
    val role: String,
    val className: String,
    val email: String,
    val phone: String,
    val username: String,
)

data class DashboardSummary(
    val courseCount: Int,
    val importantAssignmentCount: Int,
    val nextEventLabel: String,
)

data class DashboardModule(
    val title: String,
    val subtitle: String,
    val destination: PortalDestination,
    val iconRes: Int,
)

data class Course(
    val id: String,
    val title: String,
    val teacher: String,
    val schedule: String,
    val description: String,
    val progress: Int,
    val activeStudents: Int,
    val resourceCount: Int,
    val currentGrade: String,
    val resources: List<CourseResource>,
    val gradeItems: List<GradeItem>,
    val announcements: List<Announcement>,
)

data class CourseResource(
    val title: String,
    val type: String,
    val meta: String,
    val iconRes: Int,
)

data class GradeItem(
    val title: String,
    val value: String,
    val weight: String,
)

data class Announcement(
    val id: String,
    val courseId: String,
    val courseName: String,
    val title: String,
    val body: String,
    val publishedAt: String,
)

enum class AssignmentStatus(val label: String) {
    NEEDS_SUBMISSION("Belum dikumpulkan"),
    DUE_SOON("Jatuh tempo dekat"),
    SUBMITTED("Sudah dikumpulkan"),
    GRADED("Sudah dinilai"),
}

data class Assignment(
    val id: String,
    val courseId: String,
    val courseName: String,
    val title: String,
    val dueAt: String,
    val note: String,
    val status: AssignmentStatus,
)

data class CalendarEvent(
    val id: String,
    val type: String,
    val title: String,
    val dateTime: String,
    val location: String,
)

data class MessageThread(
    val id: String,
    val sender: String,
    val relatedCourse: String,
    val sentAt: String,
    val preview: String,
    val unreadCount: Int,
)

data class PortalConfig(
    val siteUrl: String,
    val platformGuess: String,
    val inspectionStatus: String,
    val note: String,
)

data class DataSystemModule(
    val title: String,
    val description: String,
    val endpoint: String,
    val status: String,
)

data class ElearningSnapshot(
    val userProfile: UserProfile,
    val dashboardModules: List<DashboardModule>,
    val courses: List<Course>,
    val assignments: List<Assignment>,
    val calendarEvents: List<CalendarEvent>,
    val messages: List<MessageThread>,
    val portalConfig: PortalConfig,
    val dataSystems: List<DataSystemModule>,
)

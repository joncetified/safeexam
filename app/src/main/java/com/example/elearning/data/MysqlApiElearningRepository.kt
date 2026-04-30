package com.example.elearning.data

import com.example.elearning.data.model.Announcement
import com.example.elearning.data.model.Assignment
import com.example.elearning.data.model.CalendarEvent
import com.example.elearning.data.model.Course
import com.example.elearning.data.model.DashboardModule
import com.example.elearning.data.model.DashboardSummary
import com.example.elearning.data.model.DataSystemModule
import com.example.elearning.data.model.ExamSession
import com.example.elearning.data.model.LoginResult
import com.example.elearning.data.model.MessageThread
import com.example.elearning.data.model.PortalConfig
import com.example.elearning.data.model.SecurityEvent
import com.example.elearning.data.model.UserProfile
import com.example.elearning.data.network.LmsApiContract
import com.example.elearning.data.network.PhpApiClient
import org.json.JSONObject

class MysqlApiElearningRepository(
    private val sessionStore: PortalSessionStore,
    private val apiClient: PhpApiClient,
) : ElearningRepository {

    private var currentExamSession: ExamSession? = sessionStore.restoreExamSession()
    private var currentUser: UserProfile = sessionStore.restoreUserProfile(defaultUser)

    override fun login(username: String, password: String): LoginResult {
        return startExamSession(studentName = username, examCode = password)
    }

    override fun startExamSession(studentName: String, examCode: String): LoginResult {
        if (studentName.isBlank() || examCode.isBlank()) {
            return LoginResult(false, "Nama siswa dan kode ujian wajib diisi.")
        }

        return try {
            val response = apiClient.post(
                "login.php",
                JSONObject()
                    .put("student_name", studentName)
                    .put("exam_code", examCode),
            )

            if (!response.optBoolean("success")) {
                return LoginResult(false, response.optString("message", "Login gagal."))
            }

            val session = ExamSession(
                sessionId = response.optInt("session_id"),
                studentName = response.optString("student_name", studentName),
                examCode = response.optString("exam_code", examCode),
                examTitle = response.optString("exam_title", "CBT Exambro"),
                examUrl = response.optString("exam_url", LmsApiContract.BASE_URL),
                startedAt = response.optString("started_at", "-"),
            )
            currentExamSession = session
            currentUser = defaultUser.copy(
                fullName = session.studentName,
                username = session.studentName,
                className = session.examTitle,
            )
            sessionStore.saveExamSession(session)

            LoginResult(true, response.optString("message", "Sesi ujian dimulai."))
        } catch (error: Exception) {
            LoginResult(false, "Tidak bisa terhubung ke server database: ${error.message}")
        }
    }

    override fun finishExamSession() {
        currentExamSession = null
        currentUser = defaultUser
        sessionStore.clear()
    }

    override fun validateExitCode(exitCode: String): LoginResult {
        val session = currentExamSession ?: return LoginResult(false, "Sesi ujian tidak aktif.")
        return try {
            val response = apiClient.post(
                "finish.php",
                JSONObject()
                    .put("session_id", session.sessionId)
                    .put("exit_code", exitCode),
            )
            val result = LoginResult(
                response.optBoolean("success"),
                response.optString("message", "Kode keluar diproses."),
            )
            if (result.success) {
                finishExamSession()
            }
            result
        } catch (error: Exception) {
            LoginResult(false, "Tidak bisa mengirim kode keluar: ${error.message}")
        }
    }

    override fun getCurrentExamSession(): ExamSession? = currentExamSession

    override fun recordSecurityEvent(type: String, message: String) {
        val session = currentExamSession ?: return
        Thread {
            try {
                apiClient.post(
                    "event.php",
                    JSONObject()
                        .put("session_id", session.sessionId)
                        .put("student_name", session.studentName)
                        .put("type", type)
                        .put("message", message),
                )
            } catch (_: Exception) {
                // Security logging must not interrupt the active exam WebView.
            }
        }.start()
    }

    override fun getSecurityEvents(limit: Int): List<SecurityEvent> = emptyList()

    override fun logout() {
        finishExamSession()
    }

    override fun isLoggedIn(): Boolean = currentExamSession != null

    override fun getPortalHomeUrl(): String = currentExamSession?.examUrl ?: LmsApiContract.BASE_URL

    override fun getCurrentUser(): UserProfile = currentUser

    override fun getDashboardSummary(): DashboardSummary = DashboardSummary(0, 0, "-")

    override fun getDashboardModules(): List<DashboardModule> = emptyList()

    override fun getRecentAnnouncements(limit: Int): List<Announcement> = emptyList()

    override fun getUrgentAssignments(limit: Int): List<Assignment> = emptyList()

    override fun getCourses(): List<Course> = emptyList()

    override fun getCourse(courseId: String): Course? = null

    override fun getAssignments(): List<Assignment> = emptyList()

    override fun getCalendarEvents(): List<CalendarEvent> = emptyList()

    override fun getMessages(): List<MessageThread> = emptyList()

    override fun getPortalConfig(): PortalConfig = PortalConfig(
        siteUrl = LmsApiContract.BASE_URL,
        platformGuess = "MySQL + PHP API",
        inspectionStatus = "Database asli",
        note = "Data ujian dibaca dan ditulis melalui PHP API ke MySQL.",
    )

    override fun getDataSystems(): List<DataSystemModule> = LmsApiContract.endpoints.map {
        DataSystemModule(
            title = it.title,
            description = it.description,
            endpoint = it.endpoint,
            status = it.status,
        )
    }

    private companion object {
        val defaultUser = UserProfile(
            fullName = "",
            role = "Peserta ujian",
            className = "",
            email = "",
            phone = "",
            username = "",
        )
    }
}

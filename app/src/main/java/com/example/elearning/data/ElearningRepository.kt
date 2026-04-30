package com.example.elearning.data

import com.example.elearning.data.model.Announcement
import com.example.elearning.data.model.Assignment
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
import com.example.elearning.data.model.CalendarEvent

interface ElearningRepository {
    fun login(username: String, password: String): LoginResult
    fun startExamSession(studentName: String, examCode: String): LoginResult
    fun finishExamSession()
    fun validateExitCode(exitCode: String): LoginResult
    fun getCurrentExamSession(): ExamSession?
    fun recordSecurityEvent(type: String, message: String)
    fun getSecurityEvents(limit: Int = 5): List<SecurityEvent>
    fun logout()
    fun isLoggedIn(): Boolean
    fun getPortalHomeUrl(): String
    fun getCurrentUser(): UserProfile
    fun getDashboardSummary(): DashboardSummary
    fun getDashboardModules(): List<DashboardModule>
    fun getRecentAnnouncements(limit: Int = 3): List<Announcement>
    fun getUrgentAssignments(limit: Int = 3): List<Assignment>
    fun getCourses(): List<Course>
    fun getCourse(courseId: String): Course?
    fun getAssignments(): List<Assignment>
    fun getCalendarEvents(): List<CalendarEvent>
    fun getMessages(): List<MessageThread>
    fun getPortalConfig(): PortalConfig
    fun getDataSystems(): List<DataSystemModule>
}

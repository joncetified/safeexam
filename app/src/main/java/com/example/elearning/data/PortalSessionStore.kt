package com.example.elearning.data

import android.content.Context
import com.example.elearning.data.model.ExamSession
import com.example.elearning.data.model.UserProfile

class PortalSessionStore(context: Context) {

    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveLogin(userProfile: UserProfile) {
        preferences.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_FULL_NAME, userProfile.fullName)
            .putString(KEY_ROLE, userProfile.role)
            .putString(KEY_CLASS_NAME, userProfile.className)
            .putString(KEY_EMAIL, userProfile.email)
            .putString(KEY_PHONE, userProfile.phone)
            .putString(KEY_USERNAME, userProfile.username)
            .apply()
    }

    fun saveExamSession(session: ExamSession) {
        preferences.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putInt(KEY_SESSION_ID, session.sessionId)
            .putString(KEY_FULL_NAME, session.studentName)
            .putString(KEY_ROLE, "Peserta ujian")
            .putString(KEY_CLASS_NAME, session.examTitle)
            .putString(KEY_EMAIL, "")
            .putString(KEY_PHONE, "")
            .putString(KEY_USERNAME, session.studentName)
            .putString(KEY_EXAM_CODE, session.examCode)
            .putString(KEY_EXAM_TITLE, session.examTitle)
            .putString(KEY_EXAM_URL, session.examUrl)
            .putString(KEY_STARTED_AT, session.startedAt)
            .apply()
    }

    fun restoreExamSession(): ExamSession? {
        if (!preferences.getBoolean(KEY_LOGGED_IN, false)) {
            return null
        }

        val examCode = preferences.getString(KEY_EXAM_CODE, null) ?: return null
        val sessionId = preferences.getInt(KEY_SESSION_ID, 0)
        val studentName = preferences.getString(KEY_FULL_NAME, null).orEmpty()
        val examTitle = preferences.getString(KEY_EXAM_TITLE, "Ujian aktif").orEmpty()
        val examUrl = preferences.getString(KEY_EXAM_URL, null) ?: return null
        val startedAt = preferences.getString(KEY_STARTED_AT, "-").orEmpty()
        return ExamSession(
            sessionId = sessionId,
            studentName = studentName,
            examCode = examCode,
            examTitle = examTitle,
            examUrl = examUrl,
            startedAt = startedAt,
        )
    }

    fun clear() {
        preferences.edit().clear().apply()
    }

    fun restoreUserProfile(defaultProfile: UserProfile): UserProfile {
        val loggedIn = preferences.getBoolean(KEY_LOGGED_IN, false)
        if (!loggedIn) {
            return defaultProfile
        }

        return defaultProfile.copy(
            fullName = preferences.getString(KEY_FULL_NAME, defaultProfile.fullName).orEmpty(),
            role = preferences.getString(KEY_ROLE, defaultProfile.role).orEmpty(),
            className = preferences.getString(KEY_CLASS_NAME, defaultProfile.className).orEmpty(),
            email = preferences.getString(KEY_EMAIL, defaultProfile.email).orEmpty(),
            phone = preferences.getString(KEY_PHONE, defaultProfile.phone).orEmpty(),
            username = preferences.getString(KEY_USERNAME, defaultProfile.username).orEmpty(),
        )
    }

    fun isLoggedIn(): Boolean = preferences.getBoolean(KEY_LOGGED_IN, false)

    private companion object {
        const val PREFS_NAME = "elearning_session"
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_FULL_NAME = "full_name"
        const val KEY_ROLE = "role"
        const val KEY_CLASS_NAME = "class_name"
        const val KEY_EMAIL = "email"
        const val KEY_PHONE = "phone"
        const val KEY_USERNAME = "username"
        const val KEY_EXAM_CODE = "exam_code"
        const val KEY_EXAM_TITLE = "exam_title"
        const val KEY_EXAM_URL = "exam_url"
        const val KEY_STARTED_AT = "started_at"
        const val KEY_SESSION_ID = "session_id"
    }
}

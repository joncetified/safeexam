package com.example.elearning.ui.common

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.elearning.R
import com.example.elearning.data.model.PortalDestination

fun PortalDestination.navId(): Int {
    return when (this) {
        PortalDestination.PORTAL -> R.id.portalFragment
        PortalDestination.COURSES -> R.id.coursesFragment
        PortalDestination.ASSIGNMENTS -> R.id.assignmentsFragment
        PortalDestination.CALENDAR -> R.id.calendarFragment
        PortalDestination.MESSAGES -> R.id.messagesFragment
        PortalDestination.PROFILE -> R.id.profileFragment
    }
}

fun NavController.navigateSingleTop(destinationId: Int, args: Bundle? = null) {
    if (currentDestination?.id != destinationId) {
        navigate(destinationId, args)
    }
}

fun LinearLayout.inflate(layoutInflater: LayoutInflater, layoutId: Int) =
    layoutInflater.inflate(layoutId, this, false)

fun LinearLayout.showEmptyState(message: String) {
    removeAllViews()
    val emptyView = TextView(context).apply {
        text = message
        textSize = 14f
        setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        val padding = (16 * context.resources.displayMetrics.density).toInt()
        setPadding(padding, padding, padding, padding)
    }
    addView(emptyView)
}

fun TextView.applyBadgeStyle(
    @ColorRes backgroundColor: Int,
    @ColorRes textColor: Int,
) {
    val density = resources.displayMetrics.density
    background = android.graphics.drawable.GradientDrawable().apply {
        shape = android.graphics.drawable.GradientDrawable.RECTANGLE
        cornerRadius = 999f
        setColor(ContextCompat.getColor(context, backgroundColor))
    }
    setTextColor(ContextCompat.getColor(context, textColor))
    setPadding(
        (12 * density).toInt(),
        (6 * density).toInt(),
        (12 * density).toInt(),
        (6 * density).toInt(),
    )
}

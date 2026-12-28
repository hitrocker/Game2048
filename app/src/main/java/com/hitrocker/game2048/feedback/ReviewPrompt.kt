package com.hitrocker.game2048.feedback

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Shows Google Play's in-app rating sheet. Play decides whether it actually appears (it has its
 * own quota, and never shows for sideloaded or debug installs), and the result says nothing about
 * what the player did, so the game simply carries on either way.
 */
suspend fun requestPlayReview(context: Context) {
    val activity = context.findActivity() ?: return
    try {
        val manager = ReviewManagerFactory.create(activity)
        val reviewInfo = manager.requestReview()
        manager.launchReview(activity, reviewInfo)
    } catch (e: Exception) {
        // No Play Store, offline, or quota reached: never worth interrupting the game over.
        FirebaseCrashlytics.getInstance().log("In-app review unavailable: ${e.message}")
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

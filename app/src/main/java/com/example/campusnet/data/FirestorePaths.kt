package com.example.campusnet.data

/**
 * Central Firestore collection and field paths for Campus Net.
 */
object FirestorePaths {
    const val USERS = "users"
    const val NOTES = "notes"
    const val PROBLEMS = "problems"
    const val CAMPUS_PLACES = "campus_places"
    const val MESSAGES = "messages"
    const val CHATS = "chats"

    object UserFields {
        const val EMAIL = "email"
        const val DISPLAY_NAME = "displayName"
        const val ROLE = "role"
        const val APPROVAL_STATUS = "approvalStatus"
        const val CREATED_AT = "createdAt"
    }

    object NoteFields {
        const val TITLE = "title"
        const val SUBJECT = "subject"
        const val UPLOADED_BY = "uploadedBy"
        const val UPLOADED_BY_NAME = "uploadedByName"
        const val DOWNLOAD_URL = "downloadUrl"
        const val STATUS = "status"
        const val CREATED_AT = "createdAt"
        const val REVIEWED_BY = "reviewedBy"
        const val REVIEWED_AT = "reviewedAt"
    }

    object ProblemFields {
        const val TITLE = "title"
        const val DESCRIPTION = "description"
        const val SUBMITTED_BY = "submittedBy"
        const val SUBMITTED_BY_NAME = "submittedByName"
        const val STATUS = "status"
        const val CREATED_AT = "createdAt"
        const val CATEGORY = "category"
        const val ASSIGNED_TO = "assignedTo"
        const val RESOLVED_AT = "resolvedAt"
    }
}

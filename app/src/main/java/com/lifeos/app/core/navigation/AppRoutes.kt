package com.lifeos.app.core.navigation

object AppRoutes {
    const val HOME = "home"
    const val NOTES = "notes"
    const val CALENDAR = "calendar"
    const val INSIGHTS = "insights"
    const val SETTINGS = "settings"

    const val TASKS = "tasks"
    const val WORK = "work"
    const val PROJECTS = "projects"
    const val BIRTHDAYS = "birthdays"
    const val FINANCE = "finance"
    const val LEARNING = "learning"
    const val CAREER = "career"
    const val INVESTMENTS = "investments"
    const val NOTIFICATIONS = "notifications"
    const val LOGIN = "login"

    const val NOTE_EDITOR = "note_editor?noteId={noteId}"
    const val TASK_EDITOR = "task_editor?taskId={taskId}"
    const val WORK_EDITOR = "work_editor?workId={workId}"
    const val WORK_DETAIL = "work_detail/{workId}"
    const val PROJECT_EDITOR = "project_editor?projectId={projectId}"
    const val EVENT_EDITOR = "event_editor?eventId={eventId}"
    const val BIRTHDAY_EDITOR = "birthday_editor?birthdayId={birthdayId}"
    const val TRANSACTION_EDITOR = "transaction_editor?transactionId={transactionId}"
    const val LEARNING_EDITOR = "learning_editor?trackId={trackId}"
    const val CAREER_EDITOR = "career_editor?applicationId={applicationId}"
    const val CAREER_DETAIL = "career_detail/{applicationId}"
    const val HOLDING_EDITOR = "holding_editor?holdingId={holdingId}"
    const val HOLDING_DETAIL = "holding_detail/{holdingId}"

    fun noteEditor(id: String? = null): String =
        if (id == null) "note_editor" else "note_editor?noteId=$id"

    fun taskEditor(id: String? = null): String =
        if (id == null) "task_editor" else "task_editor?taskId=$id"

    fun workEditor(id: String? = null): String =
        if (id == null) "work_editor" else "work_editor?workId=$id"

    fun workDetail(id: String): String = "work_detail/$id"

    fun projectEditor(id: String? = null): String =
        if (id == null) "project_editor" else "project_editor?projectId=$id"

    fun eventEditor(id: String? = null): String =
        if (id == null) "event_editor" else "event_editor?eventId=$id"

    fun birthdayEditor(id: String? = null): String =
        if (id == null) "birthday_editor" else "birthday_editor?birthdayId=$id"

    fun transactionEditor(id: String? = null): String =
        if (id == null) "transaction_editor" else "transaction_editor?transactionId=$id"

    fun learningEditor(id: String? = null): String =
        if (id == null) "learning_editor" else "learning_editor?trackId=$id"

    fun careerEditor(id: String? = null): String =
        if (id == null) "career_editor" else "career_editor?applicationId=$id"

    fun careerDetail(id: String): String = "career_detail/$id"

    fun holdingEditor(id: String? = null): String =
        if (id == null) "holding_editor" else "holding_editor?holdingId=$id"

    fun holdingDetail(id: String): String = "holding_detail/$id"

    fun isFullScreen(route: String?): Boolean {
        if (route == null) return false
        return route in setOf(
            NOTE_EDITOR,
            TASK_EDITOR,
            WORK_EDITOR,
            WORK_DETAIL,
            PROJECT_EDITOR,
            EVENT_EDITOR,
            BIRTHDAY_EDITOR,
            TRANSACTION_EDITOR,
            LEARNING_EDITOR,
            CAREER_EDITOR,
            CAREER_DETAIL,
            HOLDING_EDITOR,
            HOLDING_DETAIL,
            NOTIFICATIONS,
            LOGIN
        )
    }
}

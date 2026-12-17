package com.mindarc.routiq.domain.model

enum class AttendanceStatus(val displayName: String) {
    PENDING("Pending"),
    PRESENT("Present"),
    ABSENT("Absent"),
    LEAVE("Leave")
}

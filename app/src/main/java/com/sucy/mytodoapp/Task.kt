package com.sucy.mytodoapp

import com.google.firebase.Timestamp

data class Task(
    var id: String = "",
    var title: String = "",
    var description: String? = null,
    var deadline: Long = 0,
    var completed: Boolean = false,
    var createdAt: Timestamp? = null
)

package com.oskuuh43.readflow.domain

data class Book(
    val id: String,
    val title: String,
    val author: String = "Unknown author",
    val progress: Float = 0f,
    val coverPath: String? = null,
    val filePath: String? = null,
    val lastReadLocator: String? = null
)

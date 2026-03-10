package com.example.studentmanagerapp

import com.google.gson.annotations.SerializedName

data class Student(
    val id: Int? = null,
    val documentId: String? = null,
    @SerializedName("numStu") val number: Long,
    val name: String,
    @SerializedName("average") val grade: Float
) {
    val status: String
        get() = when {
            grade >= 10f -> "ADMIS"
            grade >= 5f -> "REDOUBLANT"
            else -> "EXCLUS"
        }
}

// Strapi Wrappers
data class StrapiResponse<T>(
    val data: T,
    val meta: Meta? = null
)

data class StrapiRequest<T>(
    val data: T
)

data class Meta(
    val pagination: Pagination? = null
)

data class Pagination(
    val page: Int,
    val pageSize: Int,
    val pageCount: Int,
    val total: Int
)

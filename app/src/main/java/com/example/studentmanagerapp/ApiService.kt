package com.example.studentmanagerapp

import retrofit2.http.*

interface ApiService {
    @GET("students")
    suspend fun getStudents(
        @Query("sort") sort: String? = null,
        @Query("pagination[page]") page: Int? = null,
        @Query("pagination[pageSize]") pageSize: Int? = null
    ): StrapiResponse<List<Student>>

    @POST("students")
    suspend fun addStudent(@Body request: StrapiRequest<Student>): StrapiResponse<Student>

    @PUT("students/{documentId}")
    suspend fun updateStudent(
        @Path("documentId") documentId: String,
        @Body request: StrapiRequest<Student>
    ): StrapiResponse<Student>

    @DELETE("students/{documentId}")
    suspend fun deleteStudent(@Path("documentId") documentId: String)
}

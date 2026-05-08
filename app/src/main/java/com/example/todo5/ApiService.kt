package com.example.todo5

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // READ – get all tasks
    @GET("api.php")
    suspend fun getAllTasks(
        @Query("action") action: String = "read"
    ): Response<List<Task>>

    // CREATE – add a new task
    @POST("api.php")
    suspend fun createTask(
        @Query("action") action: String = "create",
        @Body task: Task
    ): Response<Map<String, Any>>

    // UPDATE – edit a task
    @PUT("api.php")
    suspend fun updateTask(
        @Query("action") action: String = "update",
        @Body task: Task
    ): Response<Map<String, Any>>

    // DELETE – remove a task
    @DELETE("api.php")
    suspend fun deleteTask(
        @Query("action") action: String = "delete",
        @Query("id") id: Int
    ): Response<Map<String, Any>>

    // TOGGLE done/undone
    @PUT("api.php")
    suspend fun toggleTask(
        @Query("action") action: String = "toggle",
        @Body task: Task
    ): Response<Map<String, Any>>
}
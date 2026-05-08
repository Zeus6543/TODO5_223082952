package com.example.todo5

import com.google.gson.annotations.SerializedName

data class Task(
    @SerializedName("id")          val id: Int = 0,
    @SerializedName("title")       var title: String = "",
    @SerializedName("description") var description: String = "",
    @SerializedName("is_done")     var isDone: Int = 0,
    @SerializedName("priority")    var priority: String = "low",
    @SerializedName("created_at")  val createdAt: String = ""
)
package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UploadResponse(

    @Json(name = "status")
    val status: String,

    @Json(name = "path")
    val path: String?
)
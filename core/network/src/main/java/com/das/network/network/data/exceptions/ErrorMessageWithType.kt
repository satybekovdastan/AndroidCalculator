package com.das.network.network.data.exceptions

import com.google.gson.annotations.SerializedName

data class ErrorMessageWithType(
    @SerializedName("msg")
    val message: String?,
    @SerializedName("type")
    val type: String?
)

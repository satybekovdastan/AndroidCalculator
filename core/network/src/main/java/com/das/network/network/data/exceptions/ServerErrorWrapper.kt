package com.das.network.network.data.exceptions

import com.google.gson.annotations.SerializedName

data class ServerErrorWrapper(
    @SerializedName("error_code")
    val errorCode: String?,
    @SerializedName("msg")
    val message: String?
)

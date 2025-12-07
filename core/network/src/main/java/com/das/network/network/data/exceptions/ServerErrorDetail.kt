package com.das.network.network.data.exceptions

import com.google.gson.annotations.SerializedName

data class ServerErrorDetail(
    @SerializedName("detail")
    val detail: List<ErrorMessageWithType>?
)

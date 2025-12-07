package com.das.api.responses

import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * @param id ??
 */

data class LoanApplicationResponse(
    @SerializedName("id") val id: Int? = null
) : Serializable

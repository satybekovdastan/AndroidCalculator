package com.example.api.model


import com.google.gson.annotations.SerializedName
import com.das.api.responses.LoanApplicationResponse
import java.io.Serializable

data class LoanModel(
    @SerializedName("id")
    val id: Int?
) : Serializable

fun LoanApplicationResponse.toModel(): LoanModel {
    return LoanModel(
        id = id
    )
}

package com.das.api.requests

import com.google.gson.annotations.SerializedName

data class LoanApplicationRequest(
    @SerializedName("amount") val amount: Int,
    @SerializedName("period") val period: Int,
    @SerializedName("totalRepayment") val totalRepayment: Int
)



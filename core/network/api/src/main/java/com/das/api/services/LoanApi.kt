package com.das.api.services

import retrofit2.http.Body
import retrofit2.http.POST
import com.das.api.constants.Endpoints
import com.das.api.requests.LoanApplicationRequest
import com.das.api.responses.LoanApplicationResponse

interface LoanApi {
    @POST(Endpoints.APPLY_LOAN)
    suspend fun apply(@Body request: LoanApplicationRequest): LoanApplicationResponse

}

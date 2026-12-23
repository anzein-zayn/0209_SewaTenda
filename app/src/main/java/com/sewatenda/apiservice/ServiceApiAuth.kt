package com.sewatenda.apiservice

import com.sewatenda.modeldata.ApiResponse
import com.sewatenda.modeldata.LoginData
import com.sewatenda.modeldata.LoginRequest
import com.sewatenda.modeldata.RefreshData
import com.sewatenda.modeldata.RefreshRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface ServiceApiAuth {
    @POST("auth/register")
    suspend fun register(@Body body: com.sewatenda.modeldata.RegisterRequest): ApiResponse<com.sewatenda.modeldata.UserDto>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): ApiResponse<RefreshData>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): ApiResponse<Unit?>
}

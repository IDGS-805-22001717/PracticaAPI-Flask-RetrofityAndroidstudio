package com.julloam.hotelreservationapp.data.repository

import com.julloam.hotelreservationapp.data.model.HotelReservation
import com.julloam.hotelreservationapp.data.network.ApiService
import retrofit2.HttpException
import java.io.IOException

class HotelRepository(
    private val apiService: ApiService
) {

    suspend fun getReservations(): Result<List<HotelReservation>> {
        return try {
            val response = apiService.getReservations()
            Result.success(response)
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: Verifica tu conexión a Internet"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor: ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error desconocido: ${e.message}"))
        }
    }

    suspend fun createReservation(reservation: HotelReservation): Result<HotelReservation> {
        return try {
            val response = apiService.createReservation(reservation)
            Result.success(response)
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: Verifica tu conexión a Internet"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor: ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error desconocido: ${e.message}"))
        }
    }

    suspend fun updateReservation(id: Int, reservation: HotelReservation): Result<HotelReservation> {
        return try {
            val response = apiService.updateReservation(id, reservation)
            Result.success(response)
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: Verifica tu conexión a Internet"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor: ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error desconocido: ${e.message}"))
        }
    }

    suspend fun deleteReservation(id: Int): Result<Unit> {
        return try {
            apiService.deleteReservation(id)
            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(Exception("Error de conexión: Verifica tu conexión a Internet"))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor: ${e.message()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error desconocido: ${e.message}"))
        }
    }
}
package com.julloam.hotelreservationapp.data.network

import com.julloam.hotelreservationapp.data.model.HotelReservation
import retrofit2.http.*

interface ApiService {

    // GET - Obtener todas las reservaciones
    @GET("reservaciones")
    suspend fun getReservations(): List<HotelReservation>

    // GET - Obtener una reservación por ID
    @GET("reservaciones/{id}")
    suspend fun getReservationById(
        @Path("id") id: Int
    ): HotelReservation

    // POST - Crear nueva reservación
    @POST("reservaciones")
    suspend fun createReservation(
        @Body reservation: HotelReservation
    ): HotelReservation

    // PUT - Actualizar reservación existente
    @PUT("reservaciones/{id}")
    suspend fun updateReservation(
        @Path("id") id: Int,
        @Body reservation: HotelReservation
    ): HotelReservation

    // DELETE - Eliminar reservación
    @DELETE("reservaciones/{id}")
    suspend fun deleteReservation(
        @Path("id") id: Int
    ): Unit
}
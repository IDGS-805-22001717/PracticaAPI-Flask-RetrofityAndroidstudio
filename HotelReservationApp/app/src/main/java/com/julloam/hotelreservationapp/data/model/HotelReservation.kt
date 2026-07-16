package com.julloam.hotelreservationapp.data.model

import com.google.gson.annotations.SerializedName

data class HotelReservation(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("nombre_cliente")
    val nombreCliente: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("telefono")
    val telefono: String,

    @SerializedName("hotel")
    val hotel: String,

    @SerializedName("habitacion")
    val habitacion: String,

    @SerializedName("fecha_entrada")
    val fechaEntrada: String,

    @SerializedName("fecha_salida")
    val fechaSalida: String,

    @SerializedName("numero_huespedes")
    val numeroHuespedes: Int,

    @SerializedName("observaciones")
    val observaciones: String? = null
)
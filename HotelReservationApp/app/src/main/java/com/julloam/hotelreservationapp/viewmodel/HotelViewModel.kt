package com.julloam.hotelreservationapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.julloam.hotelreservationapp.data.model.HotelReservation
import com.julloam.hotelreservationapp.data.network.RetrofitInstance
import com.julloam.hotelreservationapp.data.repository.HotelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

// ========== ESTADOS DE LA UI ==========
sealed class HotelUiState {
    object Loading : HotelUiState()
    data class Success(val reservations: List<HotelReservation>) : HotelUiState()
    data class Error(val message: String) : HotelUiState()
    object Empty : HotelUiState()
}

// ========== ESTADO DEL FORMULARIO ==========
data class FormState(
    val editingId: Int? = null,
    val nombreCliente: String = "",
    val email: String = "",
    val telefono: String = "",
    val hotel: String = "",
    val habitacion: String = "",
    val fechaEntrada: String = "",
    val fechaSalida: String = "",
    val numeroHuespedes: String = "",
    val observaciones: String = ""
)

// ========== CAMPOS DEL FORMULARIO ==========
enum class FormField {
    NOMBRE_CLIENTE, EMAIL, TELEFONO, HOTEL, HABITACION,
    FECHA_ENTRADA, FECHA_SALIDA, NUMERO_HUESPEDES, OBSERVACIONES
}

// ========== ESTADO DEL DIÁLOGO DE ELIMINACIÓN ==========
data class DeleteDialogState(
    val reservationId: Int,
    val clientName: String
)

// ========== VIEWMODEL PRINCIPAL ==========
class HotelViewModel(
    private val repository: HotelRepository
) : ViewModel() {

    // Estado de la UI
    private val _uiState = MutableStateFlow<HotelUiState>(HotelUiState.Empty)
    val uiState: StateFlow<HotelUiState> = _uiState.asStateFlow()

    // Estado para el formulario
    private val _formState = MutableStateFlow(FormState())
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    // Estado para el diálogo de confirmación de eliminación
    private val _deleteDialogState = MutableStateFlow<DeleteDialogState?>(null)
    val deleteDialogState: StateFlow<DeleteDialogState?> = _deleteDialogState.asStateFlow()

    // Estado de carga para operaciones específicas
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Mensaje de error para el Snackbar
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Inicializar cargando reservaciones
    init {
        loadReservations()
    }

    // ========== OPERACIONES CRUD ==========

    // GET - Cargar todas las reservaciones
    fun loadReservations() {
        viewModelScope.launch {
            _uiState.value = HotelUiState.Loading
            _isLoading.value = true

            val result = repository.getReservations()

            result.onSuccess { reservations ->
                _uiState.value = if (reservations.isEmpty()) {
                    HotelUiState.Empty
                } else {
                    HotelUiState.Success(reservations)
                }
            }.onFailure { exception ->
                _uiState.value = HotelUiState.Error(exception.message ?: "Error al cargar reservaciones")
                _errorMessage.value = exception.message ?: "Error al cargar reservaciones"
            }

            _isLoading.value = false
        }
    }

    // POST - Crear nueva reservación
    fun createReservation() {
        val currentForm = _formState.value

        if (!validateForm()) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            val reservation = HotelReservation(
                nombreCliente = currentForm.nombreCliente,
                email = currentForm.email,
                telefono = currentForm.telefono,
                hotel = currentForm.hotel,
                habitacion = currentForm.habitacion,
                fechaEntrada = currentForm.fechaEntrada,
                fechaSalida = currentForm.fechaSalida,
                numeroHuespedes = currentForm.numeroHuespedes.toIntOrNull() ?: 1,
                observaciones = currentForm.observaciones
            )

            val result = repository.createReservation(reservation)

            result.onSuccess {
                resetForm()
                _errorMessage.value = "✅ Reservación creada exitosamente"
                // 🔥 Esperar un momento y recargar
                delay(300)
                loadReservations()
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Error al crear reservación"
            }

            _isLoading.value = false
        }
    }

    // PUT - Actualizar reservación existente
    fun updateReservation() {
        val currentForm = _formState.value
        val id = currentForm.editingId

        if (id == null) {
            _errorMessage.value = "Error: No se puede actualizar una reservación sin ID"
            return
        }

        if (!validateForm()) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true

            val reservation = HotelReservation(
                id = id,
                nombreCliente = currentForm.nombreCliente,
                email = currentForm.email,
                telefono = currentForm.telefono,
                hotel = currentForm.hotel,
                habitacion = currentForm.habitacion,
                fechaEntrada = currentForm.fechaEntrada,
                fechaSalida = currentForm.fechaSalida,
                numeroHuespedes = currentForm.numeroHuespedes.toIntOrNull() ?: 1,
                observaciones = currentForm.observaciones
            )

            val result = repository.updateReservation(id, reservation)

            result.onSuccess {
                resetForm()
                _errorMessage.value = "✅ Reservación actualizada exitosamente"
                delay(500)
                loadReservations()
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Error al actualizar reservación"
            }

            _isLoading.value = false
        }
    }

    // DELETE - Eliminar reservación
    fun deleteReservation(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repository.deleteReservation(id)

            result.onSuccess {
                _deleteDialogState.value = null
                _errorMessage.value = "✅ Reservación eliminada exitosamente"
                delay(300)
                loadReservations()
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Error al eliminar reservación"
            }

            _isLoading.value = false
        }
    }

    // ========== FUNCIONES DEL FORMULARIO ==========

    fun updateFormField(field: FormField, value: String) {
        _formState.value = when (field) {
            FormField.NOMBRE_CLIENTE -> _formState.value.copy(nombreCliente = value)
            FormField.EMAIL -> _formState.value.copy(email = value)
            FormField.TELEFONO -> _formState.value.copy(telefono = value)
            FormField.HOTEL -> _formState.value.copy(hotel = value)
            FormField.HABITACION -> _formState.value.copy(habitacion = value)
            FormField.FECHA_ENTRADA -> _formState.value.copy(fechaEntrada = value)
            FormField.FECHA_SALIDA -> _formState.value.copy(fechaSalida = value)
            FormField.NUMERO_HUESPEDES -> _formState.value.copy(numeroHuespedes = value)
            FormField.OBSERVACIONES -> _formState.value.copy(observaciones = value)
        }
    }

    fun loadReservationForEditing(reservation: HotelReservation) {
        _formState.value = FormState(
            editingId = reservation.id,
            nombreCliente = reservation.nombreCliente,
            email = reservation.email,
            telefono = reservation.telefono,
            hotel = reservation.hotel,
            habitacion = reservation.habitacion,
            fechaEntrada = reservation.fechaEntrada,
            fechaSalida = reservation.fechaSalida,
            numeroHuespedes = reservation.numeroHuespedes.toString(),
            observaciones = reservation.observaciones ?: ""
        )
    }

    fun resetForm() {
        _formState.value = FormState()
    }

    fun showDeleteDialog(reservation: HotelReservation) {
        _deleteDialogState.value = DeleteDialogState(
            reservationId = reservation.id ?: 0,
            clientName = reservation.nombreCliente
        )
    }

    fun dismissDeleteDialog() {
        _deleteDialogState.value = null
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    // ========== VALIDACIÓN DEL FORMULARIO ==========

    private fun validateForm(): Boolean {
        val form = _formState.value

        if (form.nombreCliente.isBlank()) {
            _errorMessage.value = "❌ El nombre del cliente es obligatorio"
            return false
        }
        if (form.email.isBlank()) {
            _errorMessage.value = "❌ El email es obligatorio"
            return false
        }
        if (form.telefono.isBlank()) {
            _errorMessage.value = "❌ El teléfono es obligatorio"
            return false
        }
        if (form.hotel.isBlank()) {
            _errorMessage.value = "❌ El nombre del hotel es obligatorio"
            return false
        }
        if (form.habitacion.isBlank()) {
            _errorMessage.value = "❌ El tipo de habitación es obligatorio"
            return false
        }
        if (form.fechaEntrada.isBlank()) {
            _errorMessage.value = "❌ La fecha de entrada es obligatoria"
            return false
        }
        if (form.fechaSalida.isBlank()) {
            _errorMessage.value = "❌ La fecha de salida es obligatoria"
            return false
        }
        if (form.numeroHuespedes.isBlank()) {
            _errorMessage.value = "❌ El número de huéspedes es obligatorio"
            return false
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(form.email).matches()) {
            _errorMessage.value = "❌ El email no tiene un formato válido"
            return false
        }

        val numero = form.numeroHuespedes.toIntOrNull()
        if (numero == null || numero < 1) {
            _errorMessage.value = "❌ El número de huéspedes debe ser mayor a 0"
            return false
        }

        if (!isValidDate(form.fechaEntrada)) {
            _errorMessage.value = "❌ La fecha de entrada debe tener formato YYYY-MM-DD"
            return false
        }
        if (!isValidDate(form.fechaSalida)) {
            _errorMessage.value = "❌ La fecha de salida debe tener formato YYYY-MM-DD"
            return false
        }

        return true
    }

    private fun isValidDate(date: String): Boolean {
        return date.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = HotelRepository(RetrofitInstance.apiService)
                return HotelViewModel(repository) as T
            }
        }
    }
}
package com.julloam.hotelreservationapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.julloam.hotelreservationapp.ui.components.LoadingIndicator
import com.julloam.hotelreservationapp.viewmodel.FormField
import com.julloam.hotelreservationapp.viewmodel.HotelUiState
import com.julloam.hotelreservationapp.viewmodel.HotelViewModel

// Colores personalizados
val PrimaryPurple = Color(0xFF6C3CE1)
val PrimaryPurpleLight = Color(0xFF8B6BFF)
val SecondaryPink = Color(0xFFFF6B8A)
val BackgroundGray = Color(0xFFF5F7FA)
val CardWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF1A1A2E)
val TextGray = Color(0xFF6B7280)
val AccentOrange = Color(0xFFFF8A3C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditReservationScreen(
    navController: NavController,
    reservationId: Int?,
    viewModel: HotelViewModel = viewModel(
        factory = HotelViewModel.Factory
    )
) {
    val formState by viewModel.formState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var shouldNavigateBack by remember { mutableStateOf(false) }

    LaunchedEffect(errorMessage) {
        if (errorMessage?.startsWith("✅") == true) {
            kotlinx.coroutines.delay(500)
            shouldNavigateBack = true
        }
    }

    LaunchedEffect(shouldNavigateBack) {
        if (shouldNavigateBack) {
            viewModel.resetForm()
            navController.navigateUp()
        }
    }

    LaunchedEffect(reservationId) {
        if (reservationId != null) {
            if (uiState is HotelUiState.Empty) {
                viewModel.loadReservations()
            }

            when (uiState) {
                is HotelUiState.Success -> {
                    val reservations = (uiState as HotelUiState.Success).reservations
                    val reservation = reservations.find { it.id == reservationId }
                    if (reservation != null) {
                        viewModel.loadReservationForEditing(reservation)
                    }
                }
                else -> {
                    viewModel.loadReservations()
                }
            }
        }
    }

    LaunchedEffect(uiState, reservationId) {
        if (reservationId != null && uiState is HotelUiState.Success) {
            val reservations = (uiState as HotelUiState.Success).reservations
            val reservation = reservations.find { it.id == reservationId }
            if (reservation != null && formState.editingId != reservationId) {
                viewModel.loadReservationForEditing(reservation)
            }
        }
    }

    if (reservationId == null) {
        navController.navigateUp()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Editar Reservación",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetForm()
                        navController.navigateUp()
                    }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryPurple
                )
            )
        },
        containerColor = BackgroundGray
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundGray)
        ) {
            if (isLoading) {
                LoadingIndicator()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Tarjeta de título decorativa
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = AccentOrange
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✏️",
                                fontSize = 28.sp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Modifica los datos",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Formulario
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = CardWhite
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // ID de la reservación (mostrar pero no editable)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🔑",
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ID de Reservación:",
                                    color = TextGray,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = PrimaryPurple.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = " #${formState.editingId ?: "---"} ",
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Divider(
                                color = TextGray.copy(alpha = 0.2f),
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Nombre del Cliente
                            CustomTextFieldStyled(
                                value = formState.nombreCliente,
                                onValueChange = {
                                    viewModel.updateFormField(FormField.NOMBRE_CLIENTE, it)
                                },
                                label = "Nombre del Cliente",
                                icon = "👤"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Email
                            CustomTextFieldStyled(
                                value = formState.email,
                                onValueChange = {
                                    viewModel.updateFormField(FormField.EMAIL, it)
                                },
                                label = "Correo Electrónico",
                                icon = "📧",
                                keyboardType = KeyboardType.Email
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Teléfono
                            CustomTextFieldStyled(
                                value = formState.telefono,
                                onValueChange = {
                                    viewModel.updateFormField(FormField.TELEFONO, it)
                                },
                                label = "Teléfono",
                                icon = "📱",
                                keyboardType = KeyboardType.Phone
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Hotel
                            CustomTextFieldStyled(
                                value = formState.hotel,
                                onValueChange = {
                                    viewModel.updateFormField(FormField.HOTEL, it)
                                },
                                label = "Nombre del Hotel",
                                icon = "🏨"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Habitación
                            CustomTextFieldStyled(
                                value = formState.habitacion,
                                onValueChange = {
                                    viewModel.updateFormField(FormField.HABITACION, it)
                                },
                                label = "Tipo de Habitación",
                                icon = "🛏️",
                                placeholder = "Ej: Doble, Suite, Individual"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Fechas
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CustomTextFieldStyled(
                                    value = formState.fechaEntrada,
                                    onValueChange = {
                                        viewModel.updateFormField(FormField.FECHA_ENTRADA, it)
                                    },
                                    label = "Fecha Entrada",
                                    icon = "📅",
                                    placeholder = "YYYY-MM-DD",
                                    modifier = Modifier.weight(1f)
                                )

                                CustomTextFieldStyled(
                                    value = formState.fechaSalida,
                                    onValueChange = {
                                        viewModel.updateFormField(FormField.FECHA_SALIDA, it)
                                    },
                                    label = "Fecha Salida",
                                    icon = "📅",
                                    placeholder = "YYYY-MM-DD",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Número de Huéspedes
                            CustomTextFieldStyled(
                                value = formState.numeroHuespedes,
                                onValueChange = {
                                    viewModel.updateFormField(FormField.NUMERO_HUESPEDES, it)
                                },
                                label = "Número de Huéspedes",
                                icon = "👥",
                                keyboardType = KeyboardType.Number,
                                placeholder = "1"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Observaciones
                            CustomTextFieldStyled(
                                value = formState.observaciones,
                                onValueChange = {
                                    viewModel.updateFormField(FormField.OBSERVACIONES, it)
                                },
                                label = "Observaciones",
                                icon = "📝",
                                placeholder = "Opcional"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Botones
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateReservation()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentOrange
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Actualizar",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.resetForm()
                                navController.navigateUp()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SecondaryPink
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Cancelar",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Mostrar mensaje de éxito
            if (errorMessage?.startsWith("✅") == true) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.BottomCenter)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFDCFCE7)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✅",
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = errorMessage!!,
                            color = Color(0xFF16A34A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Mostrar mensaje de error
            if (errorMessage != null && !errorMessage!!.startsWith("✅")) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.BottomCenter)
                        .shadow(4.dp, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFEE2E2)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "❌",
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = errorMessage!!,
                            color = Color(0xFFDC2626),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
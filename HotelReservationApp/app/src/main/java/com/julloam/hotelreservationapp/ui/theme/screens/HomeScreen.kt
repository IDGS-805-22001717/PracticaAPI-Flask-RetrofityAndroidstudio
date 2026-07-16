package com.julloam.hotelreservationapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.julloam.hotelreservationapp.data.model.HotelReservation
import com.julloam.hotelreservationapp.ui.components.DeleteConfirmationDialog
import com.julloam.hotelreservationapp.ui.components.ErrorDialog
import com.julloam.hotelreservationapp.ui.components.LoadingIndicator
import com.julloam.hotelreservationapp.viewmodel.HotelUiState
import com.julloam.hotelreservationapp.viewmodel.HotelViewModel
import com.julloam.hotelreservationapp.ui.theme.PrimaryPurple
import com.julloam.hotelreservationapp.ui.theme.SecondaryPink
import com.julloam.hotelreservationapp.ui.theme.BackgroundGray
import com.julloam.hotelreservationapp.ui.theme.CardWhite
import com.julloam.hotelreservationapp.ui.theme.TextDark
import com.julloam.hotelreservationapp.ui.theme.TextGray
import com.julloam.hotelreservationapp.ui.theme.PrimaryPurpleLight



// Colores personalizados

val AccentGreen = Color(0xFF22C55E)
val AccentBlue = Color(0xFF3B82F6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HotelViewModel = viewModel(
        factory = HotelViewModel.Factory
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val deleteDialogState by viewModel.deleteDialogState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadReservations()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reservaciones",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryPurple
                ),
                actions = {
                    IconButton(onClick = {
                        viewModel.resetForm()
                        navController.navigate("add_reservation")
                    }) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Agregar reservación",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.resetForm()
                    navController.navigate("add_reservation")
                },
                containerColor = SecondaryPink,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(60.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Agregar reservación",
                    modifier = Modifier.size(30.dp)
                )
            }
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
                when (uiState) {
                    is HotelUiState.Success -> {
                        val reservations = (uiState as HotelUiState.Success).reservations
                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Header con resumen
                            ReservationHeader(
                                totalReservations = reservations.size
                            )
                            ReservationList(
                                reservations = reservations,
                                onEdit = { reservation ->
                                    viewModel.loadReservationForEditing(reservation)
                                    navController.navigate("edit_reservation/${reservation.id}")
                                },
                                onDelete = { reservation ->
                                    viewModel.showDeleteDialog(reservation)
                                }
                            )
                        }
                    }
                    HotelUiState.Empty -> {
                        EmptyState()
                    }
                    is HotelUiState.Error -> {
                        val error = uiState as HotelUiState.Error
                        ErrorState(
                            message = error.message,
                            onRetry = { viewModel.loadReservations() }
                        )
                    }
                    HotelUiState.Loading -> {
                        LoadingIndicator()
                    }
                }
            }

            if (errorMessage != null) {
                ErrorDialog(
                    message = errorMessage!!,
                    onDismiss = { viewModel.clearErrorMessage() }
                )
            }

            if (deleteDialogState != null) {
                DeleteConfirmationDialog(
                    clientName = deleteDialogState!!.clientName,
                    onConfirm = {
                        viewModel.deleteReservation(deleteDialogState!!.reservationId)
                    },
                    onDismiss = { viewModel.dismissDeleteDialog() }
                )
            }
        }
    }
}

@Composable
fun ReservationHeader(totalReservations: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryPurple
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Hotel,
                        tint = Color.White,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column {
                    Text(
                        text = "Total de Reservaciones",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                    Text(
                        text = "$totalReservations",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "🏨",
                        fontSize = 20.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ReservationList(
    reservations: List<HotelReservation>,
    onEdit: (HotelReservation) -> Unit,
    onDelete: (HotelReservation) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(reservations) { reservation ->
            ReservationCard(
                reservation = reservation,
                onEdit = { onEdit(reservation) },
                onDelete = { onDelete(reservation) }
            )
        }
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun ReservationCard(
    reservation: HotelReservation,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
            // Encabezado con nombre y hotel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Avatar con inicial
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                getAvatarColor(reservation.nombreCliente)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = reservation.nombreCliente.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Column {
                        Text(
                            text = reservation.nombreCliente,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = TextDark
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🏨",
                                fontSize = 12.sp
                            )
                            Text(
                                text = reservation.hotel,
                                fontSize = 13.sp,
                                color = TextGray
                            )
                        }
                    }
                }
                // Botones de acción
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = SecondaryPink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Detalles en formato de etiquetas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoChip(
                    icon = "📅",
                    text = "${reservation.fechaEntrada} → ${reservation.fechaSalida}"
                )
                InfoChip(
                    icon = "👤",
                    text = "${reservation.numeroHuespedes}"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoChip(
                    icon = "📧",
                    text = reservation.email
                )
                InfoChip(
                    icon = "📱",
                    text = reservation.telefono
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoChip(
                    icon = "🛏️",
                    text = reservation.habitacion,
                    color = AccentOrange
                )
            }

            if (!reservation.observaciones.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📝 ${reservation.observaciones}",
                    fontSize = 12.sp,
                    color = TextGray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun InfoChip(
    icon: String,
    text: String,
    color: Color = PrimaryPurpleLight
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.1f),
        modifier = Modifier
            .wrapContentWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 11.sp
            )
            Text(
                text = text,
                fontSize = 11.sp,
                color = TextDark.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(PrimaryPurple.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🏨",
                    fontSize = 60.sp
                )
            }
            Text(
                text = "No hay reservaciones",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = "Presiona el botón + para agregar una",
                fontSize = 14.sp,
                color = TextGray
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "😅",
                fontSize = 60.sp
            )
            Text(
                text = "¡Ups! Algo salió mal",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = message,
                fontSize = 14.sp,
                color = TextGray
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Reintentar", color = Color.White)
            }
        }
    }
}

fun getAvatarColor(name: String): Color {
    val colors = listOf(
        Color(0xFF6C3CE1),
        Color(0xFFFF6B8A),
        Color(0xFF22C55E),
        Color(0xFF3B82F6),
        Color(0xFFF59E0B),
        Color(0xFFEF4444),
        Color(0xFF8B5CF6),
        Color(0xFFEC4899)
    )
    val index = name.hashCode() % colors.size
    return colors[if (index < 0) index + colors.size else index]
}
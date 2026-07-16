package com.julloam.hotelreservationapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.julloam.hotelreservationapp.viewmodel.HotelViewModel
import com.julloam.hotelreservationapp.ui.theme.PrimaryPurple
import com.julloam.hotelreservationapp.ui.theme.SecondaryPink
import com.julloam.hotelreservationapp.ui.theme.BackgroundGray
import com.julloam.hotelreservationapp.ui.theme.CardWhite
import com.julloam.hotelreservationapp.ui.theme.TextDark
import com.julloam.hotelreservationapp.ui.theme.TextGray
import com.julloam.hotelreservationapp.ui.theme.PrimaryPurpleLight

// Colores personalizados (mismos que en HomeScreen)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReservationScreen(
    navController: NavController,
    viewModel: HotelViewModel = viewModel(
        factory = HotelViewModel.Factory
    )
) {
    val formState by viewModel.formState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var shouldNavigateBack by remember { mutableStateOf(false) }

    LaunchedEffect(errorMessage) {
        if (errorMessage?.startsWith("✅") == true) {
            kotlinx.coroutines.delay(500)
            shouldNavigateBack = true
        }
    }

    LaunchedEffect(shouldNavigateBack) {
        if (shouldNavigateBack) {
            navController.navigateUp()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nueva Reservación",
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
                            containerColor = PrimaryPurple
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
                                text = "Completa los datos",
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
                                viewModel.createReservation()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryPurple
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Guardar",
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

@Composable
fun CustomTextFieldStyled(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String = "",
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = label, color = TextGray, fontSize = 14.sp)
            }
        },
        placeholder = {
            if (placeholder.isNotEmpty()) {
                Text(text = placeholder, color = TextGray.copy(alpha = 0.5f))
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        isError = isError,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryPurple,
            unfocusedBorderColor = TextGray.copy(alpha = 0.3f),
            focusedLabelColor = PrimaryPurple,
            unfocusedLabelColor = TextGray
        ),
        singleLine = true
    )
}
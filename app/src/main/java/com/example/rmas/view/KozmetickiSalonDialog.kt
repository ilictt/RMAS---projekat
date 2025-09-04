package com.example.rmas.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.rmas.model.data.KozmetickiSalon
import com.example.rmas.model.data.BeautyService
import com.example.rmas.viewmodel.AuthUserViewModel
import com.example.rmas.viewmodel.ReviewViewModel

@Composable
fun KozmetickiSalonItem(
    kozmetickiSalon: KozmetickiSalon,
    onCardClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onCardClick),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF5F5)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = kozmetickiSalon.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = kozmetickiSalon.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Phone",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = kozmetickiSalon.phoneNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        }
    }
}
@Composable
fun KozmetickiSalonDialog(
    kozmetickiSalon: KozmetickiSalon,
    viewModel: ReviewViewModel,
    authUserViewModel: AuthUserViewModel,
    services: List<BeautyService>,
    onDismiss: () -> Unit
) {
    val currentUser by authUserViewModel.currentUser.collectAsState()

    LaunchedEffect(kozmetickiSalon) {
        viewModel.getAverageMarkForSalon(kozmetickiSalon.name, kozmetickiSalon.address)
        viewModel.loadReviewsForSalon(kozmetickiSalon.name, kozmetickiSalon.address)
    }

    var showReviewDialog by remember { mutableStateOf(false) }
    var showReviewsDialog by remember { mutableStateOf(false) }
    var isDialogVisible by remember { mutableStateOf(true) }
if (isDialogVisible) {
    Dialog(
        onDismissRequest = {
            isDialogVisible = false
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.8f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF5F5)
            )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                IconButton(
                    onClick = {
                        isDialogVisible = false
                        onDismiss()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Zatvori"
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = kozmetickiSalon.name,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.width(35.dp))
                    Spacer(modifier = Modifier.height(30.dp))


                    Text(
                        text = "Adresa: ${kozmetickiSalon.address}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Broj telefona: ${kozmetickiSalon.phoneNumber}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        "Kozmetički brendovi:",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        kozmetickiSalon.cosmeticBrands.joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        "Radno vreme",
                        style = MaterialTheme.typography.titleMedium
                    )
                    kozmetickiSalon.workingHours.forEach { hours ->
                        Text("• $hours", style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(modifier = Modifier.height(8.dp))


                    Text("Usluge i cenovnik:", style = MaterialTheme.typography.titleMedium)
                    if (services.isNotEmpty()) {
                        services.forEach { service ->
                            Text(
                                "• ${service.name}: ${service.price} din",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        Text(
                            "Trenutno nema dostupnih usluga",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Button(
                            onClick = { showReviewsDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Recenzije",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(15.dp))
                            Text(
                                text = "Pogledaj recenzije",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

    if (showReviewDialog) {
        ReviewDialog(
            kozmetickiSalon = kozmetickiSalon,
            viewModel = viewModel,
            onDismiss = { showReviewDialog = false },
            onSubmit = {
                currentUser?.let { user ->
                    viewModel.submitReview(user.email, kozmetickiSalon.name, kozmetickiSalon.address)
                }
                showReviewDialog = false
            }
        )
    }

    if (showReviewsDialog) {
        ReviewsDialog(
            kozmetickiSalon = kozmetickiSalon,
            viewModel = viewModel,
            onDismiss = { showReviewsDialog = false },
            onLeaveReview = {
                showReviewsDialog = true
                showReviewDialog = true
            }
        )
    }
}
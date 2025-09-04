package com.example.rmas.view


import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.twotone.AccountCircle
import androidx.compose.material.icons.twotone.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.rmas.R
import com.example.rmas.model.data.BeautyService
import com.example.rmas.model.data.KozmetickiSalon
import com.example.rmas.model.service.LocationService
import com.example.rmas.viewmodel.AuthUserViewModel
import com.example.rmas.viewmodel.LocationViewModel
import com.example.rmas.viewmodel.ReviewViewModel
import com.example.rmas.viewmodel.SalonViewModel
import com.example.rmas.viewmodel.SearchViewModel


@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    navController: NavController,
    locationViewModel: LocationViewModel,
    authUserViewModel: AuthUserViewModel,
    reviewViewModel: ReviewViewModel,
    salonViewModel: SalonViewModel,
    searchViewModel: SearchViewModel
) {
    val context = LocalContext.current
    var isServiceRunning by remember { mutableStateOf(true) }
    val salons by salonViewModel.salons.collectAsState()
    var selectedSalon by remember { mutableStateOf<KozmetickiSalon?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var servicesForSelectedSalon by remember { mutableStateOf<List<BeautyService>>(emptyList()) }

    var searchExpanded by remember { mutableStateOf(false) }
    val searchResults by searchViewModel.searchResults.collectAsState()

    val displayedSalons = if (searchViewModel.searchQuery.collectAsState().value.isNotEmpty()) searchResults else salons
    val searchQuery by searchViewModel.searchQuery.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .background(MaterialTheme.colorScheme.primary)
        ) {
            if (!searchExpanded) {
                Text(
                    "\uD83D\uDC85 Beauty zona",
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 18.dp, end = 100.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            if (searchExpanded) {
                TextField(
                    value = searchQuery,
                    onValueChange = { newQuery ->
                        searchViewModel.updateSearchQuery(newQuery)
                        searchViewModel.performSearch(salons)
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = { Text("Pretraži...") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedPlaceholderColor = Color.Gray,
                        unfocusedPlaceholderColor = Color.White,
                        focusedIndicatorColor = Color.Blue,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }

            IconButton(
                onClick = { searchExpanded = !searchExpanded },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 72.dp)
            ) {
                Icon(
                    imageVector = if (searchExpanded) Icons.Default.Search else Icons.Default.Search,
                    contentDescription = "Pretraga",
                    tint = Color.White
                )
            }

            IconButton(
                onClick = {
                    if (isServiceRunning) {
                        stopLocationService(context)
                    } else {
                        startLocationService(context)
                    }
                    isServiceRunning = !isServiceRunning
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
            ) {
                Icon(
                    painter = if (isServiceRunning)
                        painterResource(id = R.drawable.baseline_stop_24)
                    else painterResource(id = R.drawable.baseline_play_arrow_24),
                    contentDescription = if (isServiceRunning) "Zaustavi servis" else "Pokreni servis",
                    tint = Color.White
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),

        ) {
            items(displayedSalons) { kozmetickiSalon ->
                KozmetickiSalonItem(kozmetickiSalon,
                    onCardClick = {
                        selectedSalon = kozmetickiSalon
                        salonViewModel.fetchServicesForSalon(
                            kozmetickiSalon.services ?: emptyList()
                        ) { fetchedServices ->
                            servicesForSelectedSalon = fetchedServices
                            showDialog = true
                        }
                    }
                )
            }
        }


        Box(modifier = Modifier.fillMaxWidth()) {
            FloatingActionButton(
                onClick = { navController.navigate("mapScreen") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.TwoTone.LocationOn,
                    contentDescription = "Otvori mapu",
                    tint = Color.White
                )
            }
            FloatingActionButton(
                onClick = { navController.navigate("about") },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "O nama",
                    tint = Color.White
                )
            }

            FloatingActionButton(
                onClick = { navController.navigate("profileScreen") },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.TwoTone.AccountCircle,
                    contentDescription = "Profil",
                    tint = Color.White
                )
            }
        }
    }

    if (showDialog && selectedSalon != null) {
        KozmetickiSalonDialog(
            kozmetickiSalon = selectedSalon!!,
            viewModel = reviewViewModel,
            authUserViewModel = authUserViewModel,
            services = servicesForSelectedSalon,
            onDismiss = { showDialog = false }
        )
    }
}

private fun startLocationService(context: Context) {
    val serviceIntent = Intent(context, LocationService::class.java)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(serviceIntent)
    } else {
        context.startService(serviceIntent)
    }
}

private fun stopLocationService(context: Context) {
    context.stopService(Intent(context, LocationService::class.java))
}
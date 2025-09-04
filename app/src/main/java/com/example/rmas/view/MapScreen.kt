package com.example.rmas.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.rmas.R
import com.example.rmas.model.data.BeautyService
import com.example.rmas.model.data.KozmetickiSalon
import com.example.rmas.viewmodel.AuthUserViewModel
import com.example.rmas.viewmodel.LocationViewModel
import com.example.rmas.viewmodel.ReviewViewModel
import com.example.rmas.viewmodel.SalonViewModel
import com.example.rmas.viewmodel.SearchViewModel
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MapScreen(
    navController: NavController,
    viewModel: LocationViewModel,
    salonViewModel: SalonViewModel,
    reviewViewModel: ReviewViewModel,
    authUser: AuthUserViewModel,
    searchViewModel: SearchViewModel
) {
    val location = viewModel.location.collectAsState().value
    val saloni by salonViewModel.salons.collectAsState()

    val searchQuery by searchViewModel.searchQuery.collectAsState()
    val searchResults by searchViewModel.searchResults.collectAsState()

    var searchExpanded by remember { mutableStateOf(false) }

    val defaultPosition = location?.let { loc ->
        LatLng(loc.latitude, loc.longitude)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = defaultPosition?.let { CameraPosition.fromLatLngZoom(it, 10f) }!!
    }

    fun vectorToBitmap(context: Context, drawableId: Int): BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(context, drawableId)
        drawable?.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
        val bitmap = Bitmap.createBitmap(drawable?.intrinsicWidth ?: 1, drawable?.intrinsicHeight ?: 1, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable?.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var selectedSalon by remember { mutableStateOf<KozmetickiSalon?>(null) }
    val bottomSheetState = rememberModalBottomSheetState()
    var servicesForSelectedSalon by remember { mutableStateOf<List<BeautyService>>(emptyList()) }
    val searchRadius by searchViewModel.searchRadius.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            location?.let { loc ->
                Marker(
                    state = MarkerState(position = LatLng(loc.latitude, loc.longitude)),
                    title = "Vaša lokacija",
                    icon = vectorToBitmap(context, R.drawable.baseline_account_circle_24)
                )
            }

            val displayedSalons = if (searchExpanded) searchResults else saloni

            displayedSalons.forEach { salon ->
                Marker(
                    state = MarkerState(
                        position = LatLng(
                            salon.location.latitude,
                            salon.location.longitude
                        )
                    ),
                    title = salon.name,
                    onClick = {
                        selectedSalon = salon
                        salonViewModel.fetchServicesForSalon(
                            salon.services ?: emptyList()
                        ) { fetchedServices ->
                            servicesForSelectedSalon = fetchedServices
                            showDialog = true
                        }
                        true
                    }
                )
            }
        }

        // Pretraga
        if (searchExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Color.White)
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { newQuery ->
                            searchViewModel.updateSearchQuery(newQuery)
                            searchViewModel.performSearch(saloni)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        placeholder = { Text("Pretraži salone...") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.Transparent,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.DarkGray,
                            focusedIndicatorColor = Color.Blue,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    TextField(
                        value = searchRadius.toString(),
                        onValueChange = { newRadius ->
                            newRadius.toFloatOrNull()?.let { floatRadius ->
                                if (floatRadius > 0) {
                                    searchViewModel.updateSearchRadius(floatRadius)
                                    location?.let { loc ->
                                        val userLatLng = LatLng(loc.latitude, loc.longitude)
                                        searchViewModel.performSearchWithRadius(saloni, userLatLng, floatRadius)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Radijus pretrage (m)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.LightGray,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.DarkGray,
                            focusedIndicatorColor = Color.Blue,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }

        if (showDialog && selectedSalon != null) {
            KozmetickiSalonDialog(
                kozmetickiSalon = selectedSalon!!,
                viewModel = reviewViewModel,
                authUserViewModel = authUser,
                services = servicesForSelectedSalon,
                onDismiss = { showDialog = false }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { searchExpanded = !searchExpanded },
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Pretraga",
                    tint = Color.Black
                )
            }

            FloatingActionButton(
                onClick = { navController.navigate("home") }
            ) {
                Icon(Icons.Filled.Home, contentDescription = "Home")
            }

            FloatingActionButton(
                onClick = {
                    navController.navigate("addKozmetickiSalon/${location?.latitude}/${location?.longitude}")
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Dodaj salon")
            }

            FloatingActionButton(
                onClick = {
                    if (location != null) {
                        cameraPositionState.position = CameraPosition.fromLatLngZoom(
                            LatLng(location.latitude, location.longitude), 15f
                        )
                    }
                }
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = "Moja lokacija")
            }
        }
    }
}
package com.example.rmas.view

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.rmas.model.data.BeautyService
import com.example.rmas.viewmodel.AuthUserViewModel
import com.example.rmas.viewmodel.SalonViewModel
import com.google.android.gms.maps.model.LatLng

@SuppressLint("StateFlowValueCalledInComposition")
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddKozmetickiSalonScreen(
    navController: NavController,
    viewModel: SalonViewModel,
    currentLocation: LatLng,
    authUser: AuthUserViewModel
) {
    viewModel.setCurrentLocation(currentLocation)
    val selectedServices by viewModel.selectedServices.collectAsState()
    val allServices by viewModel.allservices.collectAsState()
    var showServicesSheet by remember { mutableStateOf(false) }
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    val user by authUser.currentUser.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text("Novi kozmetički salon")
                        Icon(
                            Icons.Default.Brush,
                            contentDescription = "Salon ikonica",
                            modifier = Modifier.size(40.dp).padding(start = 8.dp),
                            tint= Color(0xFFFF9AA2)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                item { Spacer(modifier = Modifier.height(16.dp)) }

                item {
                    OutlinedTextField(
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        label = { Text("Naziv salona") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFFFF5F5),
                            focusedContainerColor = Color(0xFFFCE4EC),)
                    )
                }

                item {
                    OutlinedTextField(
                        value = viewModel.address,
                        onValueChange = { viewModel.address = it },
                        label = { Text("Tačna adresa") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFFFF5F5),
                            focusedContainerColor = Color(0xFFFCE4EC),)
                    )
                }

                item {
                    OutlinedTextField(
                        value = viewModel.phoneNumber,
                        onValueChange = { viewModel.phoneNumber = it },
                        label = { Text("Kontakt telefon") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFFFF5F5),
                            focusedContainerColor = Color(0xFFFCE4EC),)
                    )
                }

                item {
                    OutlinedTextField(
                        value = viewModel.cosmeticBrands,
                        onValueChange = { viewModel.cosmeticBrands = it },
                        label = { Text("Kozmetički brendovi") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFFFF5F5),
                            focusedContainerColor = Color(0xFFFCE4EC),)
                    )
                }

                item {
                    OutlinedTextField(
                        value = viewModel.workingHours,
                        onValueChange = { viewModel.workingHours = it },
                        label = { Text("Radno vreme") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFFFF5F5),
                            focusedContainerColor = Color(0xFFFCE4EC),)
                    )
                }

                item {
                    Button(
                        onClick = { showServicesSheet = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Dodaj usluge")
                    }
                }
            }

            Button(
                onClick = {
                    user?.let {
                        viewModel.addSalon(it.email)
                        showSuccessDialog = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(20.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Dodaj",
                    modifier = Modifier.padding(end = 10.dp)
                )
                Text("Dodaj salon")
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                viewModel.resetAddSalonSuccess()
                navController.popBackStack()
            },
            title = { Text("Uspešno") },
            text = { Text("Uspešno ste dodali kozmetički salon. Dobili ste 15 poena!") },
            confirmButton = {
                Button(onClick = {
                    showSuccessDialog = false
                    viewModel.resetAddSalonSuccess()
                    navController.popBackStack()
                }) {
                    Text("U redu")
                }
            }
        )
    }

    if (showServicesSheet) {
        BeautyServicesBottomSheet(
            viewModel = viewModel,
            allServices = allServices,
            selectedServices = selectedServices,
            onDismiss = { showServicesSheet = false },
            onAddService = { showAddServiceDialog = true },
            onServiceSelected = { service -> viewModel.toggleServiceSelection(service) }
        )
    }

    if (showAddServiceDialog) {
        AddBeautyServiceDialog(
            viewModel = viewModel,
            onDismiss = { showAddServiceDialog = false }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun BeautyServicesBottomSheet(
    viewModel: SalonViewModel,
    allServices: List<BeautyService>,
    selectedServices: List<BeautyService>,
    onDismiss: () -> Unit,
    onAddService: () -> Unit,
    onServiceSelected: (BeautyService) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredServices = allServices.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.price.toString().contains(searchQuery, ignoreCase = true)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxHeight(0.9f)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Kozmetički tretmani") },
                actions = {
                    IconButton(onClick = onAddService) {
                        Icon(Icons.Default.Add, contentDescription = "Dodaj novi tretman")
                    }
                }
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Pretraži tretmane") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(filteredServices) { service ->
                    BeautyServiceItem(
                        service = service,
                        isSelected = service in selectedServices,
                        onServiceSelected = onServiceSelected,

                    )
                }
            }
        }
    }
}

@Composable
fun BeautyServiceItem(
    service: BeautyService,
    isSelected: Boolean,
    onServiceSelected: (BeautyService) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onServiceSelected(service) },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFCE4EC)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(service.name, style = MaterialTheme.typography.bodyLarge)

            }
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = "Izabrano", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddBeautyServiceDialog(
    viewModel: SalonViewModel,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Dodaj novi tretman",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = viewModel.serviceName,
                    onValueChange = { viewModel.serviceName = it },
                    label = { Text("Naziv tretmana") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = viewModel.servicePrice,
                    onValueChange = { viewModel.servicePrice = it },
                    label = { Text("Cena") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Otkaži")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            viewModel.servicePrice.toDoubleOrNull()?.let {
                                viewModel.addService()
                                onDismiss()
                            }
                        }
                    ) {
                        Text("Dodaj")
                    }
                }
            }
        }
    }
}
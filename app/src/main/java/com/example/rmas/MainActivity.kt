package com.example.rmas

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rmas.model.service.LocationService
import com.example.rmas.model.service.ReviewRepository
import com.example.rmas.model.service.SalonRepository
import com.example.rmas.model.service.UserRepository
import com.example.rmas.ui.theme.BeautySalonTheme
import com.example.rmas.ui.theme.GradientBackground
import com.example.rmas.view.AboutScreen

import com.example.rmas.view.AddKozmetickiSalonScreen
import com.example.rmas.view.HomeScreen
import com.example.rmas.view.LoginScreen
import com.example.rmas.view.MapScreen
import com.example.rmas.view.ProfileScreen
import com.example.rmas.view.RegistrationScreen
import com.example.rmas.viewmodel.AuthUserViewModel
import com.example.rmas.viewmodel.LocationViewModel
import com.example.rmas.viewmodel.LoginViewModel
import com.example.rmas.viewmodel.ProfileViewModel
import com.example.rmas.viewmodel.RegistrationViewModel
import com.example.rmas.viewmodel.ReviewViewModel
import com.example.rmas.viewmodel.SalonViewModel
import com.example.rmas.viewmodel.SearchViewModel
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    private val locationViewModel: LocationViewModel by viewModels()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                startLocationService()
                locationViewModel.startLocationUpdates()
            } else {
                Toast.makeText(this, "Dozvola za lokaciju je odbijena", Toast.LENGTH_LONG).show()
            }
        }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance()
        )

        checkAndRequestLocationPermission()

        setContent {
            window.statusBarColor = getColor(R.color.black)
            window.navigationBarColor = getColor(R.color.black)

            BeautySalonTheme {
                GradientBackground {
                    val navController = rememberNavController()

                    val navigateTo = intent.getStringExtra("navigateTo")
                    LaunchedEffect(navigateTo) {
                        if (navigateTo == "mapScreen") {
                            navController.navigate("mapScreen")
                        }
                    }
                    AppNavigation()

                }



            }
        }
    }

    private fun checkAndRequestLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_BACKGROUND_LOCATION
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        requestBackgroundLocationPermission()
                    } else {
                        startLocationService()
                    }
                } else {
                    startLocationService()
                }
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    private fun startLocationService() {
        val intent = Intent(this, LocationService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun requestBackgroundLocationPermission() {
        if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
            AlertDialog.Builder(this)
                .setTitle("Potrebna dozvola za lokaciju u pozadini")
                .setMessage("Aplikaciji je potrebna dozvola za praćenje lokacije čak i kada je zatvorena.")
                .setPositiveButton("U redu") { _, _ ->
                    requestPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                }
                .setNegativeButton("Otkaži") { dialog, _ ->
                    dialog.dismiss()
                }
                .create()
                .show()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
    }

    override fun onResume() {
        super.onResume()
        locationViewModel.startLocationUpdates()
    }

    override fun onPause() {
        super.onPause()
        locationViewModel.stopLocationUpdates()
    }

    override fun onDestroy() {
        super.onDestroy()
        locationViewModel.stopLocationUpdates()
        stopService(Intent(this, LocationService::class.java))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel {
        LoginViewModel(UserRepository())
    }
    val regViewModel: RegistrationViewModel = viewModel {
        RegistrationViewModel(UserRepository())
    }

    val locationViewModel: LocationViewModel = viewModel()
    val salonViewModel: SalonViewModel = viewModel {
        SalonViewModel(SalonRepository(FirebaseFirestore.getInstance()))
    }
    val reviewViewModel: ReviewViewModel = viewModel {
        ReviewViewModel(ReviewRepository(FirebaseFirestore.getInstance()))
    }
    val authUserViewModel: AuthUserViewModel = viewModel()

    val searchViewModel: SearchViewModel = viewModel {
        SearchViewModel(SalonRepository(FirebaseFirestore.getInstance()))
    }

    val profileViewModel: ProfileViewModel = viewModel()

    NavHost(navController, startDestination = "login_screen") {
        composable("login_screen") {
            LoginScreen(navController, loginViewModel, authUserViewModel)
        }
        composable("register_screen") {
            RegistrationScreen(navController, regViewModel)
        }
        composable("home") {
            HomeScreen(navController, locationViewModel, authUserViewModel, reviewViewModel, salonViewModel, searchViewModel)
        }
        composable("mapScreen") {
            MapScreen(navController, locationViewModel, salonViewModel, reviewViewModel, authUserViewModel, searchViewModel)
        }
        composable("profileScreen") {
            ProfileScreen(authUserViewModel, navController, profileViewModel)
        }
        composable(
            route = "addKozmetickiSalon/{lat}/{lon}",
            arguments = listOf(
                navArgument("lat") { type = NavType.FloatType },
                navArgument("lon") { type = NavType.FloatType }
            )
        ) { backStackEntry ->
            val lat = backStackEntry.arguments?.getFloat("lat")
            val lon = backStackEntry.arguments?.getFloat("lon")
            if (lat != null && lon != null) {
                AddKozmetickiSalonScreen(
                    navController = navController,
                    viewModel = salonViewModel,
                    currentLocation = LatLng(lat.toDouble(), lon.toDouble()),
                    authUser = authUserViewModel
                )
            } else {

            }
        }
        composable("about") {
            AboutScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
    }
}
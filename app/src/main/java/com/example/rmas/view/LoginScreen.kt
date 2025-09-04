package com.example.rmas.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.rmas.R
import com.example.rmas.viewmodel.AuthUserViewModel
import com.example.rmas.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

@Composable
fun LoginScreen(navController: NavController, viewModel: LoginViewModel,authUser : AuthUserViewModel)
{
    val user by authUser.currentUser.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .imePadding()
            .verticalScroll(
                rememberScrollState()
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Login",
            fontSize = 36.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(70.dp))

        TextField(
            value = viewModel.email,
            onValueChange = { viewModel.onEmailChange(it) },
            label = { Text("Email") },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(bottom = 8.dp),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFFFF5F5),
                focusedContainerColor = Color(0xFFFFF5F5)
            )
        )

        TextField(
            value = viewModel.password,
            onValueChange = { viewModel.onPasswordChange(it) },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(bottom = 16.dp),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFFFF5F5),
                focusedContainerColor = Color(0xFFFFF5F5)
            )
        )


        Button(
            onClick = {
                coroutineScope.launch {
                    val result = viewModel.login()
                    result.onSuccess { loggedUser ->
                        authUser.setUser(loggedUser)
                        navController.navigate("home")
                        Log.d("user", loggedUser.toString())
                    }.onFailure { exception ->
                        viewModel.errorMessage = getLocalizedErrorMessage(exception.message ?: "")                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(50.dp)
        ) {
            Text("Prijavi se", fontSize = 18.sp, color = Color.White )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row {
            Text(
                text = "Nemate nalog?",
                color = Color.White
            )

            Text(
                text = " Registrujte se",
                color = Color.White, // Boja za link
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = TextDecoration.Underline
                ),
                modifier = Modifier.clickable {
                    navController.navigate("register_screen")
                }
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = viewModel.errorMessage, color = Color.Red)
        }
    }

}
private fun getLocalizedErrorMessage(error: String): String {
    return when {
        error.contains("credential is incorrect", ignoreCase = true) -> "Pogrešna email adresa ili lozinka"
        error.contains("malformed", ignoreCase = true) -> "Neispravan format email adrese"
        error.contains("expired", ignoreCase = true) -> "Sesija je istekla. Pokušajte ponovo"
        else -> "Prijava nije uspela. Pokušajte ponovo"
    }
}

package com.example.rmas.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.example.rmas.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopAppBar(
            title = { Text("O nama", color = MaterialTheme.colorScheme.primary) },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Nazad",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.salon),
                contentDescription = "Logo aplikacije",
                modifier = Modifier.size(200.dp)
            )

            Text(
                text = "O nama",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Justify,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Dobro došli u vašeg pouzdanog vodiča kroz svet lepote i nege! Naša aplikacija vam pomaže da pronađete idealan kozmetički salon u vašoj blizini, prilagođen vašim potrebama i željama.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = Color.Black
            )

            Text(
                text = "Verujemo da svako zaslužuje pristup kvalitetnim kozmetičkim uslugama. Kroz našu platformu, povezujemo vas sa proverenim salonima, autentičnim recenzijama i detaljnim informacijama o uslugama i cenama.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = Color.Black
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Pridružite nam se i pronađite svoj savršen salon lepote!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
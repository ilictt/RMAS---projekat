package com.example.rmas.view

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.rmas.model.data.KozmetickiSalon
import com.example.rmas.viewmodel.ReviewViewModel
import java.io.ByteArrayOutputStream


@Composable
fun ReviewDialog(
    kozmetickiSalon: KozmetickiSalon,
    viewModel: ReviewViewModel,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    //originalna slika
                    val originalBitmap = BitmapFactory.decodeStream(inputStream)
                    //nove dimenzije
                    val maxDimension = 1024
                    val ratio = minOf(
                        maxDimension.toFloat() / originalBitmap.width,
                        maxDimension.toFloat() / originalBitmap.height
                    )

                    val newWidth = (originalBitmap.width * ratio).toInt()
                    val newHeight = (originalBitmap.height * ratio).toInt()

                    // skalirana verzija
                    val scaledBitmap = Bitmap.createScaledBitmap(
                        originalBitmap,
                        newWidth,
                        newHeight,
                        true
                    )

                    val compressedStream = ByteArrayOutputStream()

                    // proba sa vecim kvalitetomm
                    var quality = 80
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, compressedStream)

                    // ako velicina i dalje prevelika, smanjujemo kvalitet
                    while (compressedStream.size() > 500 * 1024 && quality > 20) { // 500KB limit
                        compressedStream.reset()
                        quality -= 10
                        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, compressedStream)
                    }

                    val base64 = Base64.encodeToString(compressedStream.toByteArray(), Base64.DEFAULT)
                    viewModel.addPhoto(base64)

                    // ciscenje resursa
                    scaledBitmap.recycle()
                    originalBitmap.recycle()
                    compressedStream.close()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Leave a Review for ${kozmetickiSalon.name}", style = MaterialTheme.typography.headlineSmall)

                Spacer(modifier = Modifier.height(16.dp))

                Row {
                    for (i in 1..5) {
                        IconButton(onClick = { viewModel.mark = i }) {
                            Icon(
                                imageVector = if (i <= viewModel.mark) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = "Star $i",
                                tint = if (i <= viewModel.mark) Color.Yellow else Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = viewModel.comment,
                    onValueChange = { viewModel.comment = it },
                    label = { Text("Your comment") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { launcher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Photos")
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow {
                    items(viewModel.photos) { base64String ->
                        val imageData = Base64.decode(base64String, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.size)
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Selected photo",
                            modifier = Modifier
                                .size(100.dp)
                                .padding(4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            onSubmit()

                        },
                        enabled = viewModel.mark > 0 && viewModel.comment.isNotBlank()
                    ) {
                        Text("Submit Review")
                    }
                }
            }
        }
    }
}
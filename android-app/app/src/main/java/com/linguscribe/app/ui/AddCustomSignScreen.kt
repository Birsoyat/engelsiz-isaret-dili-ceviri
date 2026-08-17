package com.linguscribe.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguscribe.app.ui.theme.*

@Composable
fun AddCustomSignScreen(
    onBackClick: () -> Unit,
    onSaveCustomSign: (String, List<List<Float>>) -> Unit
) {
    var labelText by remember { mutableStateOf("") }
    var recordedSampleCount by remember { mutableStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Geri")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Yeni Özel İşaret Kaydet",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurfaceText
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = labelText,
            onValueChange = { labelText = it },
            label = { Text("İşaret Etiketi / Kelime Adı") },
            placeholder = { Text("Örn: Özel Selamlama") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Recording Progress & Camera Instructions Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Kamera Karşısında Hareketi Tekrar Edin",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepTealPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Kaydedilen Örnek Sayısı: $recordedSampleCount / 10",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OnSurfaceText
                )
                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { recordedSampleCount / 10.0f },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = MintAccent,
                    trackColor = SurfaceContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Record Button
        Button(
            onClick = {
                if (labelText.isNotBlank()) {
                    isRecording = true
                    if (recordedSampleCount < 10) {
                        recordedSampleCount++
                    }
                    if (recordedSampleCount >= 10) {
                        // Generate mock frame sequence for custom sign
                        val sampleFrames = List(30) { List(63) { 0.1f } }
                        onSaveCustomSign(labelText, sampleFrames)
                        isRecording = false
                    }
                }
            },
            enabled = labelText.isNotBlank() && recordedSampleCount < 10,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepTealPrimary)
        ) {
            Icon(
                imageVector = Icons.Default.FiberManualRecord,
                contentDescription = null,
                tint = if (isRecording) ErrorRed else Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (recordedSampleCount == 0) "Kayıt Başlat (Örnek Al)" else "Sonraki Örneği Kaydet ($recordedSampleCount/10)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (recordedSampleCount >= 10) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                color = SurfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✓ 10 Örnek başarıyla kaydedildi! Kişisel sözlüğünüze eklendi.",
                    modifier = Modifier.padding(16.dp),
                    color = SecondaryTeal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

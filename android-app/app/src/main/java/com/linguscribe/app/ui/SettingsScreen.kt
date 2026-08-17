package com.linguscribe.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linguscribe.app.ui.theme.*

@Composable
fun SettingsScreen(
    autoSpeakEnabled: Boolean,
    onAutoSpeakChange: (Boolean) -> Unit,
    communityOptInEnabled: Boolean,
    onCommunityOptInChange: (Boolean) -> Unit,
    customSignsCount: Int,
    onAddCustomSignClick: () -> Unit,
    onExportPackageClick: () -> Unit,
    onImportPackageClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Ayarlar",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurfaceText
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Sesli Okuma Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = DeepTealPrimary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Otomatik Sesli Okuma",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnSurfaceText
                            )
                            Text(
                                text = "Cümle tamamlanınca sesli oku",
                                fontSize = 13.sp,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = autoSpeakEnabled,
                        onCheckedChange = onAutoSpeakChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DeepTealPrimary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Topluluk Katkısı Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.0f)) {
                        Text(
                            text = "Katkılarımı Topluluğa Gönder",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurfaceText
                        )
                        Text(
                            text = "Açık rıza ile anonim landmark verilerini modele katkı için paylaş (Varsayılan: Kapalı)",
                            fontSize = 13.sp,
                            color = OnSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                    Switch(
                        checked = communityOptInEnabled,
                        onCheckedChange = onCommunityOptInChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DeepTealPrimary
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Offline Dil Paketi Bilgi Satırı
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Offline Türkçe Dil Paketi",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepTealPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "İnternetsiz ses tanıma (SpeechToText) için Android Dil Ayarlarından 'Türkçe Offline Paketi' indirildiğinden emin olun.",
                    fontSize = 13.sp,
                    color = OnSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Özel İşaret Yönetimi Section
        Text(
            text = "Kişisel İşaret Sözlüğü",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = OnSurfaceText
        )
        Text(
            text = "Kendi tanımladığınız özel hareketler ($customSignsCount adet)",
            fontSize = 13.sp,
            color = OnSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onAddCustomSignClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Yeni Özel İşaret Kaydet")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onExportPackageClick,
                modifier = Modifier
                    .weight(1.0f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer)
            ) {
                Icon(imageVector = Icons.Default.Upload, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Dışa Aktar")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onImportPackageClick,
                modifier = Modifier
                    .weight(1.0f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "İçe Aktar")
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

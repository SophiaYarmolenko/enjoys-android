package com.enjoys.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.enjoys.app.data.model.RestaurantDetail
import com.enjoys.app.navigation.Screen
import com.enjoys.app.ui.theme.*
import com.enjoys.app.ui.viewmodel.RestaurantViewModel

private val DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantScreen(restaurantId: String, navController: NavController, vm: RestaurantViewModel = viewModel()) {
    val restaurant by vm.restaurant.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    if (loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Coral)
        }
        return
    }

    val r = restaurant
    if (r == null && !loading) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(error ?: "Restaurant not found", fontWeight = FontWeight.Bold, color = TextSecondary)
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Go back", color = Coral, fontWeight = FontWeight.ExtraBold)
            }
        }
        return
    }
    if (r == null) return

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Cover image placeholder
        Box(
            modifier = Modifier.fillMaxWidth().height(220.dp).background(CardBg),
            contentAlignment = Alignment.Center
        ) {
            if (r.coverPhotoUrl != null) {
                AsyncImage(
                    model = r.coverPhotoUrl,
                    contentDescription = r.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                )
            } else {
                Text(r.name.first().toString(), fontSize = 64.sp, fontWeight = FontWeight.Black, color = Coral.copy(alpha = 0.3f))
            }
            // Back button
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 40.dp)
                    .size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.94f))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Dark)
            }
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Text(r.name, fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.8).sp)
            Text(r.type, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
            if (r.description != null) {
                Spacer(Modifier.height(8.dp))
                Text(r.description, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, lineHeight = 20.sp)
            }

            // Discounts
            if (r.activeDiscounts.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Active offers", fontWeight = FontWeight.Black, fontSize = 17.sp)
                Spacer(Modifier.height(8.dp))
                r.activeDiscounts.forEach { d ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            val badge = when (d.discountType) {
                                "PERCENTAGE" -> "-${d.value?.toInt()}%"
                                "FIXED_AMOUNT" -> "-${d.value} PLN"
                                else -> "Free"
                            }
                            Text(
                                badge,
                                fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color.White,
                                modifier = Modifier.background(Coral, RoundedCornerShape(99.dp)).padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(d.name, fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Text(d.cardTypes.joinToString(", "), fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Menu button
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { navController.navigate(Screen.Menu.createRoute(restaurantId)) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Coral)
            ) {
                Text("View menu", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }

            // Working hours
            if (r.workingHours.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text("Working hours", fontWeight = FontWeight.Black, fontSize = 17.sp)
                Spacer(Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        r.workingHours.sortedBy { it.dayOfWeek }.forEach { wh ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(DAYS.getOrElse(wh.dayOfWeek) { "?" }, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                Text("${wh.openTime} - ${wh.closeTime}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            // Address
            Spacer(Modifier.height(20.dp))
            Text("Address", fontWeight = FontWeight.Black, fontSize = 17.sp)
            Spacer(Modifier.height(6.dp))
            Text(r.address, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
            if (r.phone != null) {
                Spacer(Modifier.height(12.dp))
                Text("Phone", fontWeight = FontWeight.Black, fontSize = 17.sp)
                Spacer(Modifier.height(4.dp))
                Text(r.phone, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Coral)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

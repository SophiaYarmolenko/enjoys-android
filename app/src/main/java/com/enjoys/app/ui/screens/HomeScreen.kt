package com.enjoys.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.ui.res.painterResource
import com.enjoys.app.R
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.enjoys.app.data.auth.AuthManager
import com.enjoys.app.data.model.RestaurantSearchResult
import com.enjoys.app.navigation.Screen
import com.enjoys.app.ui.theme.*
import com.enjoys.app.ui.viewmodel.FavoritesViewModel
import com.enjoys.app.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    vm: HomeViewModel = viewModel(),
    favVm: FavoritesViewModel = viewModel()
) {
    val nearby by vm.nearby.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val isLoggedIn by AuthManager.isLoggedIn.collectAsState()
    val userEmail by AuthManager.email.collectAsState()
    val favoriteIds by favVm.favoriteIds.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
      item {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Image(
                painter = painterResource(R.drawable.enjoy_logo),
                contentDescription = "Enjoy's",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(50.dp).offset(y = 16.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Location badge
                Row(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(99.dp))
                        .background(Color.White, RoundedCornerShape(99.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("\uD83D\uDCCD", fontSize = 13.sp)
                    Text("Krakow", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Dark)
                }
                // Avatar
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Coral)
                        .clickable { navController.navigate(Screen.Account.route) },
                    contentAlignment = Alignment.Center
                ) {
                    val avatarText = if (isLoggedIn && !userEmail.isNullOrBlank())
                        userEmail!!.first().uppercase() else "?"
                    Text(avatarText, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Loyalty card
        if (isLoggedIn) {
            // Logged-in state: show filled card with user info
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(200.dp)
                    .shadow(12.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Coral, CoralLight)))
                    .clickable { navController.navigate(Screen.QrCode.createRoute("MEMBER")) }
                    .padding(16.dp)
            ) {
                // Top row: brand + badge
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("enjoy's", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text(
                        "MEMBER",
                        fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.22f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                // Center content: user avatar + email
                Column(
                    modifier = Modifier.align(Alignment.Center).offset(y = (-8).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val initial = if (!userEmail.isNullOrBlank())
                            userEmail!!.first().uppercase() else "U"
                        Text(initial, color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        userEmail ?: "Member",
                        fontSize = 14.sp, fontWeight = FontWeight.ExtraBold,
                        color = Color.White, lineHeight = 20.sp
                    )
                }
                // Bottom: show QR CTA
                Text(
                    "Tap to show QR code",
                    fontSize = 13.sp, fontWeight = FontWeight.Black, color = Dark,
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .shadow(4.dp, RoundedCornerShape(99.dp))
                        .background(Color.White, RoundedCornerShape(99.dp))
                        .padding(horizontal = 20.dp, vertical = 9.dp)
                )
            }
        } else {
            // Logged-out state: prompt to log in
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(200.dp)
                    .shadow(12.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Coral, CoralLight)))
                    .clickable { navController.navigate(Screen.Account.route) }
                    .padding(16.dp)
            ) {
                // Top row: brand + badge
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("enjoy's", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Text(
                        "MEMBER",
                        fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.22f), RoundedCornerShape(99.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                // Center content
                Column(
                    modifier = Modifier.align(Alignment.Center).offset(y = (-12).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Log in or join our club", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 20.sp)
                    Text("to use best available offers", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 20.sp)
                }
                // Bottom: CTA button
                Text(
                    "Log in / Join",
                    fontSize = 13.sp, fontWeight = FontWeight.Black, color = Dark,
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .shadow(4.dp, RoundedCornerShape(99.dp))
                        .background(Color.White, RoundedCornerShape(99.dp))
                        .padding(horizontal = 20.dp, vertical = 9.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Explore places button
        Row(modifier = Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { navController.navigate(Screen.Search.route) },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Coral),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Text("Explore places", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
            Box(
                modifier = Modifier.size(52.dp)
                    .shadow(4.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Dark),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(24.dp)) {
                    val s = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val w = size.width; val h = size.height
                    // Box lid
                    drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(w * 0.15f, h * 0.38f), size = androidx.compose.ui.geometry.Size(w * 0.7f, h * 0.17f), style = s)
                    // Box body
                    drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.55f), size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.3f), style = s)
                    // Ribbon vertical
                    drawLine(Color.White, androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.38f), androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.85f), strokeWidth = 2.dp.toPx())
                    // Bow left
                    val bowLeft = Path().apply { moveTo(w * 0.5f, h * 0.38f); cubicTo(w * 0.35f, h * 0.1f, w * 0.15f, h * 0.18f, w * 0.28f, h * 0.38f) }
                    drawPath(bowLeft, Color.White, style = s)
                    // Bow right
                    val bowRight = Path().apply { moveTo(w * 0.5f, h * 0.38f); cubicTo(w * 0.65f, h * 0.1f, w * 0.85f, h * 0.18f, w * 0.72f, h * 0.38f) }
                    drawPath(bowRight, Color.White, style = s)
                }
            }
        }

        // Hot offers section
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hot offers", fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(
                "See all",
                fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Coral,
                modifier = Modifier
                    .background(Color(0x1FF4574D), RoundedCornerShape(99.dp))
                    .clickable { navController.navigate(Screen.Search.route) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }

      } // end of header item

        // 2-column grid
        val chunked = nearby.chunked(2)
        items(chunked) { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { r ->
                    Card(
                        modifier = Modifier.weight(1f).height(210.dp).padding(bottom = 12.dp)
                            .clickable { navController.navigate(Screen.Restaurant.createRoute(r.id)) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column {
                            // Image placeholder with heart
                            Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(CardBg)) {
                                if (r.coverPhotoUrl != null) {
                                    AsyncImage(
                                        model = r.coverPhotoUrl,
                                        contentDescription = r.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(120.dp)
                                    )
                                } else {
                                    Text(
                                        r.name.first().toString(),
                                        fontSize = 36.sp, fontWeight = FontWeight.Black,
                                        color = Coral.copy(alpha = 0.25f),
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                                // Heart icon
                                val isFav = r.id in favoriteIds
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(30.dp)
                                        .shadow(3.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.92f))
                                        .clickable {
                                            if (isLoggedIn) {
                                                favVm.toggleFavorite(r.id)
                                            } else {
                                                navController.navigate(Screen.Account.route)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (isFav) "Remove from favorites" else "Add to favorites",
                                        tint = Coral,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                // Name + type
                                Text(r.name, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                Text(
                                    "${r.type}${if (r.distanceMeters != null) " · ${String.format("%.1f", r.distanceMeters!! / 1000)} km" else ""}",
                                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary
                                )
                                // Discount badges
                                if (r.activeDiscounts.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        r.activeDiscounts.take(1).forEach { d ->
                                            val badge = when (d.discountType) {
                                                "PERCENTAGE" -> "-${d.value?.toInt()}%"
                                                "FIXED_AMOUNT" -> "-${d.value?.toInt()}"
                                                else -> "Free"
                                            }
                                            Text(
                                                badge,
                                                fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
                                                modifier = Modifier
                                                    .background(Coral, RoundedCornerShape(99.dp))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (r.activeDiscounts.size > 1) {
                                            Text(
                                                "+${r.activeDiscounts.size - 1} more",
                                                fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Coral,
                                                modifier = Modifier
                                                    .background(Color(0x1FF4574D), RoundedCornerShape(99.dp))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Fill empty space if odd number
                if (row.size == 1) { Spacer(Modifier.weight(1f)) }
            }
        }

      item {
        if (loading) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Coral, strokeWidth = 3.dp)
            }
        }
        if (error != null && nearby.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error!!, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { vm.load() }) { Text("Retry", color = Coral, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
      } // end of footer item
    }
}

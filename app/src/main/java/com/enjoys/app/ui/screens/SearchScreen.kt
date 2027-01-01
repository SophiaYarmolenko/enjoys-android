package com.enjoys.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.ui.res.stringResource
import com.enjoys.app.R
import com.enjoys.app.data.auth.AuthManager
import com.enjoys.app.data.model.RestaurantSearchResult
import com.enjoys.app.navigation.Screen
import com.enjoys.app.ui.theme.*
import com.enjoys.app.ui.viewmodel.FavoritesViewModel
import com.enjoys.app.ui.viewmodel.SearchViewModel

data class FilterChip(val key: String, val labelRes: Int)

val FILTER_CHIPS = listOf(
    FilterChip("All", R.string.filter_all),
    FilterChip("Pizzeria", R.string.filter_pizzeria),
    FilterChip("Cafe", R.string.filter_cafe),
    FilterChip("Sushi", R.string.filter_sushi),
    FilterChip("Bar", R.string.filter_bar),
    FilterChip("Breakfast", R.string.filter_breakfast),
    FilterChip("Student", R.string.filter_student),
)

@Composable
fun SearchScreen(
    navController: NavController,
    vm: SearchViewModel = viewModel(),
    favVm: FavoritesViewModel = viewModel()
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val results by vm.results.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val favoriteIds by favVm.favoriteIds.collectAsState()
    val isLoggedIn by AuthManager.isLoggedIn.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.search_title), fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp)
            Row(
                modifier = Modifier
                    .shadow(4.dp, RoundedCornerShape(99.dp))
                    .background(Color.White, RoundedCornerShape(99.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text("\uD83D\uDCCD", fontSize = 13.sp)
                Text(stringResource(R.string.location_krakow), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Dark)
            }
        }

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.search_placeholder), fontWeight = FontWeight.Bold, color = TextMuted, fontSize = 15.sp) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, stringResource(R.string.search_title), tint = TextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Coral,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = Coral,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
            ),
            trailingIcon = {
                if (query.isNotBlank()) {
                    TextButton(onClick = { vm.search(query, selectedFilter) }) {
                        Text(stringResource(R.string.search_go), color = Coral, fontWeight = FontWeight.Black)
                    }
                }
            }
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FILTER_CHIPS.forEach { chip ->
                val isSelected = selectedFilter == chip.key
                Text(
                    stringResource(chip.labelRes),
                    fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                    color = if (isSelected) Color.White else Dark,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (isSelected) Coral else Color.White)
                        .clickable { selectedFilter = chip.key; vm.search(query, chip.key) }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Coral, strokeWidth = 3.dp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(results) { r ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { navController.navigate(Screen.Restaurant.createRoute(r.id)) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (r.coverPhotoUrl != null) {
                                AsyncImage(
                                    model = r.coverPhotoUrl,
                                    contentDescription = r.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)).background(CardBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        r.name.first().toString(),
                                        fontSize = 28.sp, fontWeight = FontWeight.Black,
                                        color = Coral.copy(alpha = 0.4f)
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.name, fontWeight = FontWeight.Black, fontSize = 15.sp, maxLines = 1)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    buildString {
                                        append(r.type.replaceFirstChar { it.uppercase() })
                                        if (r.distanceMeters != null) {
                                            append(" · ${String.format("%.1f", r.distanceMeters / 1000)} km")
                                        }
                                    },
                                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary
                                )
                                Text(r.address, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextMuted, maxLines = 1)
                                if (r.activeDiscounts.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        r.activeDiscounts.take(2).forEach { d ->
                                            val badge = when (d.discountType) {
                                                "PERCENTAGE" -> "-${d.value?.toInt()}%"
                                                "FIXED_AMOUNT" -> "-${d.value?.toInt()}"
                                                else -> stringResource(R.string.discount_free)
                                            }
                                            Text(
                                                badge,
                                                fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White,
                                                modifier = Modifier
                                                    .background(Coral, RoundedCornerShape(99.dp))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            val isFav = r.id in favoriteIds
                            IconButton(
                                onClick = {
                                    if (isLoggedIn) {
                                        favVm.toggleFavorite(r.id)
                                    } else {
                                        navController.navigate(Screen.Account.route)
                                    }
                                }
                            ) {
                                Icon(
                                    if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (isFav) stringResource(R.string.remove_from_favorites) else stringResource(R.string.add_to_favorites),
                                    tint = Coral,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
                if (error != null && results.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(error!!, fontWeight = FontWeight.Bold, color = TextSecondary)
                            Spacer(Modifier.height(12.dp))
                            TextButton(onClick = { vm.search(query, selectedFilter) }) {
                                Text(stringResource(R.string.retry), color = Coral, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                } else if (results.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(stringResource(R.string.no_restaurants_found), fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(stringResource(R.string.try_different_search), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

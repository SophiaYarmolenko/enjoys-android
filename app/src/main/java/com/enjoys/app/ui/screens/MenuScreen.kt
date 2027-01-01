package com.enjoys.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.stringResource
import com.enjoys.app.R
import com.enjoys.app.data.model.MenuResponse
import com.enjoys.app.ui.theme.*
import com.enjoys.app.ui.viewmodel.MenuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(restaurantId: String, navController: NavController, vm: MenuViewModel = viewModel()) {
    val menu by vm.menu.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.menu_title), fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg)
            )
        }
    ) { padding ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Coral)
            }
            return@Scaffold
        }

        val m = menu
        if (m == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error ?: stringResource(R.string.menu_not_available), fontWeight = FontWeight.Bold, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { vm.load() }) {
                        Text(stringResource(R.string.retry), color = Coral, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            m.categories.forEach { category ->
                item {
                    Text(
                        category.name,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
                items(category.dishes) { dish ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp)) {
                            if (dish.photoUrl != null) {
                                AsyncImage(
                                    model = dish.photoUrl,
                                    contentDescription = dish.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CardBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(dish.name.first().toString(), fontSize = 24.sp, fontWeight = FontWeight.Black, color = Coral.copy(alpha = 0.5f))
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(dish.name, fontWeight = FontWeight.Black, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                    Text("${dish.price.toInt()} PLN", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Dark)
                                }
                                if (dish.description != null) {
                                    Text(dish.description, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary, maxLines = 2, lineHeight = 17.sp)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (dish.weight != null) {
                                        Text(
                                            "${dish.weight}${dish.weightUnit ?: "g"}",
                                            fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
                                            color = TextMuted,
                                            modifier = Modifier
                                                .background(Color(0x0F23253A), RoundedCornerShape(99.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    dish.tags?.forEach { tag ->
                                        Text(
                                            tag,
                                            fontSize = 11.sp, fontWeight = FontWeight.Black,
                                            color = Coral,
                                            modifier = Modifier
                                                .background(Color(0x1AF4574D), RoundedCornerShape(99.dp))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (!dish.allergens.isNullOrEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        stringResource(R.string.allergens_label, dish.allergens.joinToString(", ")),
                                        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Category
import com.example.data.User
import com.example.data.Video
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.theme.*

// ==========================================
// CENTRAL NAVIGATION FRAME (SCAFFOLD)
// ==========================================
@Composable
fun AppNavigationWrapper(viewModel: MainViewModel, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(
        bottomBar = {
            if (viewModel.currentScreen != Screen.Splash && 
                viewModel.currentScreen != Screen.Login && 
                viewModel.currentScreen != Screen.Register && 
                viewModel.currentScreen != Screen.ForgotPassword &&
                viewModel.currentScreen != Screen.VideoPlayer) {
                
                NavigationBar(
                    containerColor = NavySurface,
                    tonalElevation = 4.dp
                ) {
                    val current = viewModel.currentScreen
                    
                    NavigationBarItem(
                        selected = current == Screen.Home || current == Screen.VideoDetails,
                        onClick = { viewModel.navigateTo(Screen.Home) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                        label = { Text("Início") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = BluePrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    
                    NavigationBarItem(
                        selected = current == Screen.Categories,
                        onClick = { viewModel.navigateTo(Screen.Categories) },
                        icon = { Icon(Icons.Default.Category, contentDescription = "Categorias") },
                        label = { Text("Categorias") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = BluePrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    
                    NavigationBarItem(
                        selected = current == Screen.Search,
                        onClick = { viewModel.navigateTo(Screen.Search) },
                        icon = { Icon(Icons.Default.Search, contentDescription = "Pesquisar") },
                        label = { Text("Pesquisa") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = BluePrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    
                    NavigationBarItem(
                        selected = current == Screen.Favorites,
                        onClick = { viewModel.navigateTo(Screen.Favorites) },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favoritos") },
                        label = { Text("Minha Lista") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = BluePrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    
                    NavigationBarItem(
                        selected = current == Screen.Profile || current == Screen.AdminDashboard || current == Screen.Settings,
                        onClick = { viewModel.navigateTo(Screen.Profile) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                        label = { Text("Perfil") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color.White,
                            indicatorColor = BluePrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        },
        containerColor = NavyDark,
        content = content
    )
}

// Helper Avatar Composable to draw custom placeholders
@Composable
fun UserAvatarImage(avatarUrl: String, modifier: Modifier = Modifier) {
    val gradient = when (avatarUrl) {
        "avatar_admin" -> Brush.sweepGradient(listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFFEF4444)))
        "avatar_user_1" -> Brush.sweepGradient(listOf(BluePrimary, BlueLight, BluePrimary))
        "avatar_user_2" -> Brush.sweepGradient(listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF10B981)))
        "avatar_user_3" -> Brush.sweepGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFF8B5CF6)))
        "avatar_user_4" -> Brush.sweepGradient(listOf(Color(0xFFF43F5E), Color(0xFFE11D48), Color(0xFFF43F5E)))
        else -> Brush.sweepGradient(listOf(BlueLight, BlueGlow, BlueLight))
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = when (avatarUrl) {
                "avatar_admin" -> "AD"
                "avatar_user_1" -> "US"
                "avatar_user_2" -> "G"
                "avatar_user_3" -> "M3"
                "avatar_user_4" -> "P4"
                else -> "MA"
            },
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

// ==========================================
// SCREEN 1: PÁGINA INICIAL (HOME)
// ==========================================
@Composable
fun HomeScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    val categoriesList by viewModel.categories.collectAsState()
    val featuredList by viewModel.featuredVideos.collectAsState()
    val allVideosList by viewModel.allVideos.collectAsState()
    val continueWatchingList by viewModel.userHistory.collectAsState()
    val progressMap = viewModel.watchProgressMap

    val user = viewModel.currentUser ?: User(name = "Usuário", email = "")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        // 1. Premium Header Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserAvatarImage(
                        avatarUrl = user.avatarUrl,
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { viewModel.navigateTo(Screen.Profile) }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Olá, ${user.name}!",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Assista aos melhores vídeos",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (user.isAdmin) {
                        IconButton(onClick = { viewModel.navigateTo(Screen.AdminDashboard) }) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = BlueLight)
                        }
                    }
                    IconButton(onClick = { viewModel.navigateTo(Screen.Search) }) {
                        Icon(Icons.Default.Search, contentDescription = "Pesquisar", tint = Color.White)
                    }
                }
            }
        }

        // 2. Hero Featured Banner
        if (featuredList.isNotEmpty()) {
            val featuredVideo = featuredList.first()
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { viewModel.navigateTo(Screen.VideoDetails, videoId = featuredVideo.id) }
                ) {
                    // Cover Poster
                    AsyncImage(
                        model = featuredVideo.thumbnailUrl,
                        contentDescription = "Featured Video",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Cinematic Gradient Overlay (Dark bottom, transparent top)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.95f)),
                                    startY = 150f
                                )
                            )
                    )

                    // Floating Badges & Action Texts
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(BluePrimary, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "EM DESTAQUE",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = featuredVideo.title,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "${featuredVideo.rating}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "${featuredVideo.releaseYear}", color = TextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = featuredVideo.duration, color = TextSecondary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row {
                            Button(
                                onClick = { viewModel.navigateTo(Screen.VideoPlayer, videoId = featuredVideo.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Assistir", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            val isFavorite by viewModel.isVideoFavoriteFlow(featuredVideo.id).collectAsState(initial = false)
                            OutlinedButton(
                                onClick = { viewModel.toggleFavorite(featuredVideo.id) },
                                border = BorderStroke(1.dp, Color.White),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) BlueLight else Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isFavorite) "Na Lista" else "Minha Lista", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. "Continuar Assistindo" Shelf
        val currentHistory = continueWatchingList.filter { progressMap[it.id] != null }
        if (currentHistory.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Continuar Assistindo",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(currentHistory) { video ->
                            val progress = progressMap[video.id] ?: Pair(0L, 100L)
                            val ratio = if (progress.second > 0) progress.first.toFloat() / progress.second.toFloat() else 0f
                            
                            Card(
                                modifier = Modifier
                                    .width(160.dp)
                                    .clickable { viewModel.navigateTo(Screen.VideoPlayer, videoId = video.id) },
                                colors = CardDefaults.cardColors(containerColor = NavySurface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column {
                                    Box(modifier = Modifier.height(90.dp).fillMaxWidth()) {
                                        AsyncImage(
                                            model = video.thumbnailUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        // Floating small play icon
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.6f))
                                                .align(Alignment.Center),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                        
                                        // Linear progress bar at the bottom
                                        LinearProgressIndicator(
                                            progress = { ratio.coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .align(Alignment.BottomStart),
                                            color = BlueLight,
                                            trackColor = Color.White.copy(alpha = 0.3f),
                                        )
                                    }
                                    
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(
                                            text = video.title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Parou em ${formatTime(progress.first)}",
                                            color = TextSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Categorized Video Sections
        categoriesList.forEach { category ->
            // Filter all videos that belong to this category
            val catVideos = allVideosList.filter { it.categoryId == category.id }
            if (catVideos.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Ver Todos",
                                color = BlueLight,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.clickable { 
                                    viewModel.navigateTo(Screen.Categories, categoryId = category.id) 
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(catVideos) { video ->
                                Card(
                                    modifier = Modifier
                                        .width(130.dp)
                                        .clickable { viewModel.navigateTo(Screen.VideoDetails, videoId = video.id) },
                                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column {
                                        AsyncImage(
                                            model = video.thumbnailUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .height(160.dp)
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                        )
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Text(
                                                text = video.title,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(text = "${video.rating}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = "${video.releaseYear}", color = TextSecondary, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// SCREEN 2: CATEGORIAS LIST & DETAIL
// ==========================================
@Composable
fun CategoriesScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    val categoriesList by viewModel.categories.collectAsState()
    val allVideosList by viewModel.allVideos.collectAsState()
    val selectedCatId = viewModel.selectedCategoryId

    if (selectedCatId == null) {
        // Render Categories List Grid
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Categorias de Vídeo",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categoriesList) { category ->
                    // Count videos in this category
                    val videoCount = allVideosList.count { it.categoryId == category.id }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NavySurface, NavySurfaceVariant)
                                )
                            )
                            .border(1.dp, BluePrimary.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .clickable { viewModel.navigateTo(Screen.Categories, categoryId = category.id) }
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = category.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "$videoCount vídeos",
                                color = BlueLight,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Render Category Detail Screen
        val currentCategory = categoriesList.find { it.id == selectedCatId }
        val categoryVideos = allVideosList.filter { it.categoryId == selectedCatId }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .statusBarsPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = { viewModel.navigateTo(Screen.Categories) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = currentCategory?.name ?: "Vídeos",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }

            if (categoryVideos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Category, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Nenhum vídeo nesta categoria ainda.", color = TextSecondary, fontSize = 15.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(categoryVideos) { video ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.navigateTo(Screen.VideoDetails, videoId = video.id) },
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column {
                                AsyncImage(
                                    model = video.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .height(140.dp)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = video.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(text = "${video.rating}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = video.duration, color = TextSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 3: PESQUISA (SEARCH)
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    val searchResultsList by viewModel.searchResults.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
            .statusBarsPadding()
    ) {
        // Search Input Header
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.onSearchQueryChanged(it) },
            placeholder = { Text("Pesquisar vídeos, categorias, termos...", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BlueLight) },
            trailingIcon = {
                if (viewModel.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpar", tint = Color.White)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BlueLight,
                unfocusedBorderColor = NavySurfaceVariant,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = NavySurface,
                unfocusedContainerColor = NavySurface
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        )

        if (viewModel.searchQuery.trim().isEmpty()) {
            // Suggesting Popular terms
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.TopStart
            ) {
                Column {
                    Text("Pesquisas recomendadas", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    val tags = listOf("Big Buck Bunny", "Sintel", "Natureza", "Ficção Científica", "Ação", "Drama")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        tags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(30.dp))
                                    .background(NavySurface)
                                    .border(1.dp, NavySurfaceVariant, RoundedCornerShape(30.dp))
                                    .clickable { viewModel.onSearchQueryChanged(tag) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(tag, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // Show Results
            if (searchResultsList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Nenhum vídeo encontrado para \"${viewModel.searchQuery}\"",
                            color = TextSecondary,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(searchResultsList) { video ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.navigateTo(Screen.VideoDetails, videoId = video.id) },
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column {
                                AsyncImage(
                                    model = video.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .height(130.dp)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = video.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(text = "${video.rating}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = video.duration, color = TextSecondary, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow(
    horizontalArrangement: Arrangement.Horizontal,
    verticalArrangement: Arrangement.Vertical,
    content: @Composable androidx.compose.foundation.layout.FlowRowScope.() -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = content
    )
}

// ==========================================
// SCREEN 4: MINHA LISTA / FAVORITOS
// ==========================================
@Composable
fun FavoritesScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    val favoritesList by viewModel.userFavorites.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
            .statusBarsPadding()
    ) {
        Text(
            text = "Minha Lista",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        if (favoritesList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Sua lista está vazia",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Toque no botão \"+ Minha Lista\" em qualquer vídeo para salvá-lo aqui.",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.navigateTo(Screen.Home) },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Explorar Vídeos", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(favoritesList) { video ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.navigateTo(Screen.VideoDetails, videoId = video.id) },
                        colors = CardDefaults.cardColors(containerColor = NavySurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column {
                            AsyncImage(
                                model = video.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .height(130.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                )
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = video.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(text = "${video.rating}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Remover",
                                        tint = RedError,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { viewModel.toggleFavorite(video.id) }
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

// ==========================================
// SCREEN 5: USER PROFILE & SETTINGS CONTROL
// ==========================================
@Composable
fun ProfileScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    val user = viewModel.currentUser ?: User(name = "Usuário", email = "")
    val favoritesList by viewModel.userFavorites.collectAsState()
    val historyList by viewModel.userHistory.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(user.name) }
    var editEmail by remember { mutableStateOf(user.email) }

    val avatars = listOf("avatar_user_1", "avatar_user_2", "avatar_user_3", "avatar_user_4", "avatar_admin")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Meu Perfil",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
        )

        // Profile Info Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = CardDefaults.cardColors(containerColor = NavySurface),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                UserAvatarImage(avatarUrl = user.avatarUrl, modifier = Modifier.size(80.dp))
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = user.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    text = user.email,
                    color = TextSecondary,
                    fontSize = 14.sp
                )

                if (user.isAdmin) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .background(RedError.copy(alpha = 0.2f), RoundedCornerShape(30.dp))
                            .border(1.dp, RedError.copy(alpha = 0.5f), RoundedCornerShape(30.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("ADMINISTRADOR", color = RedError, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${favoritesList.size}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text("Minha Lista", color = TextSecondary, fontSize = 12.sp)
                    }
                    VerticalDivider(color = NavySurfaceVariant, modifier = Modifier.height(30.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${historyList.size}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text("Assistidos", color = TextSecondary, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedButton(
                        onClick = { showEditProfileDialog = true },
                        border = BorderStroke(1.dp, BlueLight),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BlueLight)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Editar Dados")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Avatar Picker row
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text("Escolher Avatar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                avatars.forEach { avatar ->
                    val isSelected = user.avatarUrl == avatar
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                brush = Brush.linearGradient(listOf(BlueLight, BlueGlow)),
                                shape = CircleShape
                            )
                            .clickable { viewModel.changeAvatar(avatar) }
                    ) {
                        UserAvatarImage(avatarUrl = avatar, modifier = Modifier.fillMaxSize())
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Menu Items List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (user.isAdmin) {
                ProfileMenuItem(
                    icon = Icons.Default.AdminPanelSettings,
                    title = "Painel Administrativo",
                    subtitle = "Gerenciar vídeos, usuários e estatísticas",
                    tintColor = RedError,
                    onClick = { viewModel.navigateTo(Screen.AdminDashboard) }
                )
            }

            ProfileMenuItem(
                icon = Icons.Default.Settings,
                title = "Configurações",
                subtitle = "Qualidade de streaming e ajustes",
                tintColor = BlueLight,
                onClick = { viewModel.navigateTo(Screen.Settings) }
            )

            ProfileMenuItem(
                icon = Icons.Default.ExitToApp,
                title = "Sair do Aplicativo",
                subtitle = "Limpar login atual no dispositivo",
                tintColor = TextSecondary,
                onClick = { viewModel.logout() }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    // Edit Profile Modal Dialog
    if (showEditProfileDialog) {
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Editar Perfil", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nome Completo") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = BlueLight,
                            unfocusedBorderColor = NavySurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("E-mail") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = BlueLight,
                            unfocusedBorderColor = NavySurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProfile(editName, editEmail)
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = NavySurface
        )
    }
}

@Composable
fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tintColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tintColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tintColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        }
    }
}

// ==========================================
// SCREEN 6: VIDEO DETAILS SCREEN
// ==========================================
@Composable
fun VideoDetailsScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    val context = LocalContext.current
    val video = viewModel.currentVideoDetail
    val recommendedList = viewModel.categoryVideosForDetail
    val isFavorite by viewModel.isVideoFavoriteFlow(video?.id ?: -1).collectAsState(initial = false)

    // Load details dynamically
    LaunchedEffect(viewModel.selectedVideoId) {
        viewModel.selectedVideoId?.let { viewModel.loadVideoDetails(it) }
    }

    if (video == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BlueLight)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
    ) {
        // Video Header with Back Button and Banner image
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Back Button & Favorite Toggle Overlay
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.Home) },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
                    }

                    IconButton(
                        onClick = { viewModel.toggleFavorite(video.id) },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favoritar",
                            tint = if (isFavorite) BlueLight else Color.White
                        )
                    }
                }

                // Banner Play Overlay
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(BluePrimary)
                        .align(Alignment.Center)
                        .clickable { viewModel.navigateTo(Screen.VideoPlayer, videoId = video.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
        }

        // Details Description Content
        item {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = video.title,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Stats Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "${video.rating}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "${video.releaseYear}", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = video.duration, color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(
                        modifier = Modifier
                            .background(NavySurfaceVariant, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("GRÁTIS", color = BlueLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Control Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.navigateTo(Screen.VideoPlayer, videoId = video.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Default.PlayCircleFilled, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Assistir Agora", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            // Native Share Action
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "MA Streaming - ${video.title}")
                                putExtra(Intent.EXTRA_TEXT, "Estou assistindo a \"${video.title}\" gratuitamente no MA Streaming! Venha assistir também: ${video.videoUrl}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Compartilhar vídeo com..."))
                        },
                        border = BorderStroke(1.dp, NavySurfaceVariant),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Compartilhar", tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compartilhar")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                HorizontalDivider(color = NavySurfaceVariant)

                Spacer(modifier = Modifier.height(16.dp))

                // Overview Synopsis
                Text("Sinopse", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = video.description,
                    color = TextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(24.dp))
                
                Text("Recomendações Relacionadas", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        // Horizontal Grid/List of recommendations
        if (recommendedList.isEmpty()) {
            item {
                Text(
                    "Carregando recomendações...",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        } else {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(recommendedList) { related ->
                        Card(
                            modifier = Modifier
                                .width(120.dp)
                                .clickable { 
                                    // Navigate to same details with different id
                                    viewModel.navigateTo(Screen.VideoDetails, videoId = related.id)
                                },
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column {
                                AsyncImage(
                                    model = related.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.height(140.dp).fillMaxWidth()
                                )
                                Text(
                                    text = related.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ==========================================
// SCREEN 7: APP SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    var pushNotificationsEnabled by remember { mutableStateOf(true) }
    var streamQuality by remember { mutableStateOf("Auto") }
    val qualityOptions = listOf("Auto", "480p", "720p", "1080p", "4K")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
            .statusBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = { viewModel.navigateTo(Screen.Profile) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Configurações",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Streaming Settings Section
            item {
                Text("AJUSTES DE CONTEÚDO", color = BlueLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Qualidade do Vídeo", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Selecione sua qualidade de reprodução padrão", color = TextSecondary, fontSize = 11.sp)
                            }
                            // Quality dropdown chip toggler
                            Box {
                                var expanded by remember { mutableStateOf(false) }
                                Button(
                                    onClick = { expanded = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = NavySurfaceVariant),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(streamQuality, color = Color.White, fontSize = 12.sp)
                                }
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(NavySurfaceVariant)
                                ) {
                                    qualityOptions.forEach { opt ->
                                        DropdownMenuItem(
                                            text = { Text(opt, color = Color.White) },
                                            onClick = {
                                                streamQuality = opt
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notification Switch Section
            item {
                Text("ALERTAS & NOTIFICAÇÕES", color = BlueLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Notificações Push", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Avisar sobre novos lançamentos e novidades", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = pushNotificationsEnabled,
                            onCheckedChange = { pushNotificationsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BluePrimary,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = NavySurfaceVariant
                            )
                        )
                    }
                }
            }

            // Database cache cleanup
            item {
                Text("SEGURANÇA & DADOS", color = BlueLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = NavySurface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.currentUser?.id?.let {
                                        // Clear user progress and history
                                        viewModel.deleteProgress(-1) // triggers clear as fallback
                                    }
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Limpar Histórico", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Excluir progresso de todos os vídeos assistidos", color = TextSecondary, fontSize = 11.sp)
                            }
                            Icon(Icons.Default.Delete, contentDescription = null, tint = RedError)
                        }
                    }
                }
            }

            // App Credits
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MASLogo(scale = 0.8f)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "MA Streaming v1.0.0",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Aplicativo desenvolvido em Kotlin utilizando Jetpack Compose. Desenvolvido para oferecer streaming de vídeo gratuito e livre de anúncios.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 8: PAINEL ADMINISTRATIVO (ADMIN)
// ==========================================
@Composable
fun AdminDashboardScreen(viewModel: MainViewModel, innerPadding: PaddingValues) {
    val categoriesList by viewModel.categories.collectAsState()
    val allVideosList by viewModel.allVideos.collectAsState()
    val allUsersList by viewModel.allUsers.collectAsState()

    var activeTab by remember { mutableStateOf("Estatísticas") }
    val tabs = listOf("Estatísticas", "Vídeos", "Categorias", "Usuários")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
            .statusBarsPadding()
    ) {
        // Back Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = { viewModel.navigateTo(Screen.Profile) }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Painel Administrativo",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        // Scrollable Tabs selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEach { tab ->
                val isSelected = activeTab == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (isSelected) BluePrimary else NavySurface)
                        .border(1.dp, if (isSelected) BlueLight else NavySurfaceVariant, RoundedCornerShape(30.dp))
                        .clickable { activeTab = tab }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        HorizontalDivider(color = NavySurfaceVariant)

        // Contents based on activeTab
        when (activeTab) {
            "Estatísticas" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text("Métricas Atuais", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    item {
                        // Quick Metric Cards Grid
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(
                                title = "Total Vídeos",
                                value = "${allVideosList.size}",
                                icon = Icons.Default.Movie,
                                color = BlueLight,
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "Visualizações",
                                value = "${allVideosList.sumOf { it.viewsCount }}",
                                icon = Icons.Default.TrendingUp,
                                color = GoldAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricCard(
                                title = "Categorias",
                                value = "${categoriesList.size}",
                                icon = Icons.Default.Category,
                                color = Color(0xFF10B981),
                                modifier = Modifier.weight(1f)
                            )
                            MetricCard(
                                title = "Usuários",
                                value = "${allUsersList.size}",
                                icon = Icons.Default.Group,
                                color = Color(0xFFEC4899),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Vídeos Mais Vistos", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    val sortedVideos = allVideosList.sortedByDescending { it.viewsCount }.take(4)
                    items(sortedVideos) { video ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = video.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${video.duration} • Nota ${video.rating}", color = TextSecondary, fontSize = 11.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(BluePrimary.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("${video.viewsCount} views", color = BlueLight, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            "Vídeos" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text("Cadastrar Novo Vídeo", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    // Form
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = viewModel.adminVideoTitle,
                                    onValueChange = { viewModel.adminVideoTitle = it },
                                    label = { Text("Título do Vídeo") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = BlueLight, unfocusedBorderColor = NavySurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = viewModel.adminVideoDescription,
                                    onValueChange = { viewModel.adminVideoDescription = it },
                                    label = { Text("Descrição/Sinopse") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = BlueLight, unfocusedBorderColor = NavySurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = viewModel.adminVideoUrl,
                                    onValueChange = { viewModel.adminVideoUrl = it },
                                    label = { Text("URL de Reprodução (MP4 ou HLS/m3u8)") },
                                    placeholder = { Text("https://commondatastorage.googleapis.com/...mp4") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = BlueLight, unfocusedBorderColor = NavySurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = viewModel.adminVideoThumbnail,
                                    onValueChange = { viewModel.adminVideoThumbnail = it },
                                    label = { Text("URL da Capa (Unsplash/Web)") },
                                    placeholder = { Text("https://images.unsplash.com/...") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = BlueLight, unfocusedBorderColor = NavySurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = viewModel.adminVideoDuration,
                                    onValueChange = { viewModel.adminVideoDuration = it },
                                    label = { Text("Duração (ex: 12 min, 1h 40m)") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = BlueLight, unfocusedBorderColor = NavySurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Dropdown selector for category ID
                                Column {
                                    Text("Selecionar Categoria", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        categoriesList.forEach { cat ->
                                            val isSelected = viewModel.adminVideoCategoryId == cat.id
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) BluePrimary else NavySurfaceVariant)
                                                    .border(1.dp, if (isSelected) BlueLight else Color.Transparent, RoundedCornerShape(8.dp))
                                                    .clickable { viewModel.adminVideoCategoryId = cat.id }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(cat.name, color = Color.White, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Vídeo em Destaque (Home Banner)", color = Color.White, fontSize = 13.sp)
                                    Switch(
                                        checked = viewModel.adminVideoIsFeatured,
                                        onCheckedChange = { viewModel.adminVideoIsFeatured = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = BluePrimary)
                                    )
                                }

                                if (viewModel.adminError != null) {
                                    Text(viewModel.adminError!!, color = RedError, fontSize = 12.sp)
                                }

                                Button(
                                    onClick = { viewModel.createVideo() },
                                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Cadastrar Vídeo", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Gerenciar Vídeos Cadastrados (${allVideosList.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    items(allVideosList) { v ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = v.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(v.videoUrl, color = TextSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { viewModel.deleteVideo(v) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remover", tint = RedError)
                                }
                            }
                        }
                    }
                }
            }

            "Categorias" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text("Criar Nova Categoria", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = viewModel.adminCategoryName,
                                    onValueChange = { viewModel.adminCategoryName = it },
                                    label = { Text("Nome da Categoria") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                        focusedBorderColor = BlueLight, unfocusedBorderColor = NavySurfaceVariant
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Button(
                                    onClick = { viewModel.createCategory() },
                                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(56.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Adicionar")
                                }
                            }
                        }
                    }

                    item {
                        Text("Categorias Existentes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    items(categoriesList) { cat ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)).background(BluePrimary.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Folder, contentDescription = null, tint = BlueLight, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(cat.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                IconButton(onClick = { viewModel.deleteCategory(cat.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = RedError)
                                }
                            }
                        }
                    }
                }
            }

            "Usuários" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Controle de Usuários Cadastrados", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    items(allUsersList) { u ->
                        val isCurrentUser = viewModel.currentUser?.id == u.id
                        Card(
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatarImage(avatarUrl = u.avatarUrl, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(u.email, color = TextSecondary, fontSize = 11.sp)
                                    if (u.isAdmin) {
                                        Text("Administrador", color = RedError, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("Leitor Premium", color = BlueLight, fontSize = 10.sp)
                                    }
                                }
                                if (!isCurrentUser) {
                                    IconButton(onClick = { viewModel.deleteUser(u) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Deletar Usuário", tint = RedError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Text(title, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// Helper formatting functions
fun formatTime(ms: Long): String {
    val totalSecs = ms / 1000
    val mins = totalSecs / 60
    val secs = totalSecs % 60
    return String.format("%02d:%02d", mins, secs)
}

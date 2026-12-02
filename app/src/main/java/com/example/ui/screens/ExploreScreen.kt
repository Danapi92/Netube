package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.LegalMediaCatalog
import com.example.data.model.MediaTrack
import com.example.ui.components.YouTubeStyleVideoCard
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SubtleBorder

@Composable
fun ExploreScreen(
    searchQuery: String,
    submittedQuery: String,
    selectedCategory: String,
    searchHistory: List<String>,
    filteredItems: List<MediaTrack>,
    currentTrackId: String?,
    isPlaying: Boolean,
    favoriteIds: Set<String>,
    isYouTubeLoading: Boolean,
    isYouTubeApiKeyConfigured: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onEditSearch: () -> Unit,
    onSubmitSearch: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onPlayTrack: (MediaTrack, List<MediaTrack>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAskAiForQuery: (String) -> Unit,
    onNavigateBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val trendingQueries = listOf(
        "Lagu Indonesia terbaru",
        "Lo-Fi santai untuk tidur",
        "Musik olahraga gym 140 BPM",
        "Akustik sedih malam",
        "Blender 4K open movie",
        "Synthwave night drive"
    )

    val catalogSuggestions = if (searchQuery.isNotBlank()) {
        LegalMediaCatalog.allItems
            .filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                    it.creator.contains(searchQuery, ignoreCase = true) ||
                    it.moodTags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
            }
            .map { it.title }
            .distinct()
            .take(5)
    } else {
        emptyList()
    }

    val showingResults = submittedQuery.isNotBlank() || selectedCategory != "Semua"

    BackHandler(enabled = showingResults) {
        onEditSearch()
        onSelectCategory("Semua")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("explore_screen")
    ) {
        // Authentic YouTube Top Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    if (showingResults) {
                        onEditSearch()
                        onSelectCategory("Semua")
                    } else {
                        onNavigateBackHome()
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("explore_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali"
                )
            }

            Surface(
                shape = CircleShape,
                color = ElevatedCard,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Telusuri YouTube & Musik...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                onSearchQueryChange(it)
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(ElectricCyan),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    onSubmitSearch(searchQuery)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explore_search_input")
                        )
                    }

                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("explore_clear_search")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus teks",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = {
                    focusManager.clearFocus()
                    if (searchQuery.isNotBlank()) {
                        onSubmitSearch(searchQuery)
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .padding(start = 4.dp)
                    .clip(CircleShape)
                    .background(GlassSurface)
                    .testTag("explore_submit_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari sekarang",
                    tint = ElectricCyan
                )
            }
        }

        if (isYouTubeLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = ElectricCyan,
                trackColor = SubtleBorder
            )
        }

        // YouTube-style Filter Chips Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LegalMediaCatalog.categories) { category ->
                val selected = selectedCategory == category
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = ElevatedCard,
                        selectedContainerColor = Color.White,
                        selectedLabelColor = ObsidianBlack,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = SubtleBorder
                    ),
                    modifier = Modifier.testTag("explore_cat_$category")
                )
            }
        }

        if (!showingResults) {
            // YouTube-style Autocomplete Suggestions & Search History Mode
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                if (searchQuery.isNotBlank()) {
                    item {
                        YouTubeSuggestionRow(
                            text = searchQuery,
                            isHistory = false,
                            onClick = {
                                focusManager.clearFocus()
                                onSubmitSearch(searchQuery)
                            },
                            onFillQuery = { onSearchQueryChange(searchQuery) }
                        )
                    }
                    items(catalogSuggestions) { suggestion ->
                        YouTubeSuggestionRow(
                            text = suggestion,
                            isHistory = false,
                            onClick = {
                                focusManager.clearFocus()
                                onSubmitSearch(suggestion)
                            },
                            onFillQuery = { onSearchQueryChange(suggestion) }
                        )
                    }
                }

                val filteredHistory = if (searchQuery.isBlank()) {
                    searchHistory
                } else {
                    searchHistory.filter { it.contains(searchQuery, ignoreCase = true) }
                }

                if (filteredHistory.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Riwayat Penelusuran",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = onClearSearchHistory) {
                                Text("Hapus semua", color = ElectricCyan)
                            }
                        }
                    }

                    items(filteredHistory) { item ->
                        YouTubeSuggestionRow(
                            text = item,
                            isHistory = true,
                            onClick = {
                                focusManager.clearFocus()
                                onSubmitSearch(item)
                            },
                            onFillQuery = { onSearchQueryChange(item) },
                            onRemove = { onRemoveHistoryItem(item) }
                        )
                    }

                    item {
                        HorizontalDivider(color = SubtleBorder, modifier = Modifier.padding(vertical = 8.dp))
                    }
                }

                item {
                    Text(
                        text = if (isYouTubeApiKeyConfigured) "Populer di YouTube & Musik" else "Pencarian Populer",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                items(trendingQueries) { trend ->
                    YouTubeSuggestionRow(
                        text = trend,
                        isHistory = false,
                        isTrending = true,
                        onClick = {
                            focusManager.clearFocus()
                            onSubmitSearch(trend)
                        },
                        onFillQuery = { onSearchQueryChange(trend) }
                    )
                }
            }
        } else {
            // YouTube-style Full-Width 16:9 Video & Music Results Feed
            if (filteredItems.isEmpty() && !isYouTubeLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = NeonVioletBright,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Tidak ada hasil untuk \"${submittedQuery.ifBlank { selectedCategory }}\"",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Coba kata kunci lain atau tanyakan ke NexaAI untuk rekomendasi instan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onAskAiForQuery(submittedQuery.ifBlank { "Rekomendasikan lagu santai" }) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonPurple,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier.testTag("explore_ask_ai_fallback")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Tanya NexaAI")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        YouTubeStyleVideoCard(
                            track = item,
                            isCurrent = item.id == currentTrackId,
                            isPlaying = item.id == currentTrackId && isPlaying,
                            isFavorite = item.id in favoriteIds,
                            onClick = { onPlayTrack(item, filteredItems) },
                            onToggleFavorite = { onToggleFavorite(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YouTubeSuggestionRow(
    text: String,
    isHistory: Boolean,
    isTrending: Boolean = false,
    onClick: () -> Unit,
    onFillQuery: () -> Unit,
    onRemove: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = when {
                isHistory -> Icons.Rounded.History
                isTrending -> Icons.Rounded.TrendingUp
                else -> Icons.Rounded.Search
            },
            contentDescription = null,
            tint = if (isTrending) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(16.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (onRemove != null) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus riwayat",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        IconButton(
            onClick = onFillQuery,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Icon(
                imageVector = Icons.Rounded.NorthWest,
                contentDescription = "Isi ke kotak pencarian",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

package com.ugurbuga.nur.ui.screens.quran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.nur.data.model.Surah
import com.ugurbuga.nur.ui.components.noRippleClickable
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.theme.getCormorantFontFamily
import com.ugurbuga.nur.ui.viewmodel.QuranUiState
import nur.shared.generated.resources.Res
import nur.shared.generated.resources.clear
import nur.shared.generated.resources.favorite_surahs
import nur.shared.generated.resources.quran
import nur.shared.generated.resources.search_surah_or_dua
import nur.shared.generated.resources.surahs_count_format
import nur.shared.generated.resources.surahs_title
import nur.shared.generated.resources.verses_count_format
import org.jetbrains.compose.resources.stringResource

@Composable
fun QuranScreen(
    uiState: QuranUiState = QuranUiState(),
    onSearchQueryChange: (String) -> Unit = {},
    onFilterSelect: (String) -> Unit = {},
    onToggleFavorite: (Int) -> Unit = {},
    onSurahClick: (Int) -> Unit = {}
) {
    val cormorantFont = getCormorantFontFamily()
    val surahs = uiState.filteredSurahs
    val favoriteSurahs = uiState.favoriteSurahs
    val isTurkish =
        androidx.compose.ui.text.intl.Locale.current.language.startsWith("tr", ignoreCase = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Requirement 2: TopBar with title on left, embedded Search Field in middle
            QuranTopBar(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                cormorantFont = cormorantFont
            )

            // Requirement 5: Entire area below TopBar is scrollable via LazyColumn
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Requirement 4: Favorite Surahs section at top if any surah is favorited
                if (favoriteSurahs.isNotEmpty() && uiState.searchQuery.isBlank()) {
                    item {
                        FavoriteSurahsSection(
                            favoriteSurahs = favoriteSurahs,
                            isTurkish = isTurkish,
                            onSurahClick = onSurahClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }

                item {
                    SurahListHeader(surahCount = surahs.size)
                }

                items(surahs, key = { it.number }) { surah ->
                    val surahDisplayName =
                        if (isTurkish) surah.translationName else surah.englishName
                    val isFavorite = surah.number in uiState.favoriteSurahNumbers

                    SurahListItemCard(
                        surah = surah,
                        displayName = surahDisplayName,
                        isFavorite = isFavorite,
                        onToggleFavorite = { onToggleFavorite(surah.number) },
                        onClick = { onSurahClick(surah.number) }
                    )
                }
            }
        }
    }
}

@Composable
fun QuranTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    cormorantFont: FontFamily
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.quran),
            fontFamily = cormorantFont,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 28.sp
        )

        // Requirement 2: Embedded Search Field in TopBar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = stringResource(Res.string.search_surah_or_dua),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = stringResource(Res.string.clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            singleLine = true
        )
    }
}

@Composable
fun FavoriteSurahsSection(
    favoriteSurahs: List<Surah>,
    isTurkish: Boolean,
    onSurahClick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.favorite_surahs),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "${favoriteSurahs.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(favoriteSurahs, key = { "fav_${it.number}" }) { surah ->
                val displayName = if (isTurkish) surah.translationName else surah.englishName
                Surface(
                    modifier = Modifier
                        .width(160.dp)
                        .noRippleClickable { onSurahClick(surah.number) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = formatSurahNumber(surah.number),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            IconButton(
                                onClick = { onToggleFavorite(surah.number) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )

                        Text(
                            text = surah.arabicName,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD9B77A),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SurahListHeader(surahCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(Res.string.surahs_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(Res.string.surahs_count_format, surahCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SurahListItemCard(
    surah: Surah,
    displayName: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .noRippleClickable(onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Requirement 3: Favorite toggle icon button on the left of each surah item row
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = formatSurahNumber(surah.number),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(Res.string.verses_count_format, surah.numberOfAyahs),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = surah.arabicName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD9B77A),
                    fontSize = 20.sp
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

fun formatSurahNumber(num: Int): String {
    return if (num < 10) "00$num" else if (num < 100) "0$num" else "$num"
}

@Preview(name = "Quran Screen Light")
@Composable
fun QuranScreenLightPreview() {
    NurTheme(darkTheme = false) {
        QuranScreen(
            uiState = QuranUiState(
                surahs = listOf(
                    Surah(1, "الفَاتِحَة", "Al-Faatiha", "Fâtiha", 7, "Mekki"),
                    Surah(2, "البَقَرَة", "Al-Baqara", "Bakara", 286, "Medeni"),
                    Surah(3, "آل عِمْرَان", "Aal-i-Imraan", "Âl-i İmrân", 200, "Medeni")
                ),
                favoriteSurahNumbers = setOf(1)
            )
        )
    }
}

@Preview(name = "Quran Screen Dark")
@Composable
fun QuranScreenDarkPreview() {
    NurTheme(darkTheme = true) {
        QuranScreen(
            uiState = QuranUiState(
                searchQuery = "ugur",
                surahs = listOf(
                    Surah(1, "الفَاتِحَة", "Al-Faatiha", "Fâtiha", 7, "Mekki"),
                    Surah(2, "البَقَرَة", "Al-Baqara", "Bakara", 286, "Medeni"),
                    Surah(3, "آل عِمْرَان", "Aal-i-Imraan", "Âl-i İmrân", 200, "Medeni")
                ),
                favoriteSurahNumbers = setOf(1)
            )
        )
    }
}

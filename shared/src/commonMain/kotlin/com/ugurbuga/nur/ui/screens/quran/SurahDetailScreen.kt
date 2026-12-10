package com.ugurbuga.nur.ui.screens.quran

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.nur.data.model.Ayah
import com.ugurbuga.nur.data.model.Surah
import com.ugurbuga.nur.data.model.SurahDetail
import com.ugurbuga.nur.ui.components.noRippleClickable
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.theme.QuranLargeStyle
import com.ugurbuga.nur.ui.theme.getCormorantFontFamily
import com.ugurbuga.nur.util.rememberAudioPlayer
import nur.shared.generated.resources.Res
import nur.shared.generated.resources.arabic
import nur.shared.generated.resources.listen_surah
import nur.shared.generated.resources.next_surah
import nur.shared.generated.resources.previous_surah
import nur.shared.generated.resources.quran_reading
import nur.shared.generated.resources.quran_translation
import nur.shared.generated.resources.quran_transliteration
import nur.shared.generated.resources.revelation_info
import nur.shared.generated.resources.surah_label
import org.jetbrains.compose.resources.stringResource

val surahNamesMap = mapOf(
    1 to "Fâtiha", 2 to "Bakara", 3 to "Âl-i İmrân", 4 to "Nisâ", 5 to "Mâide",
    6 to "En'âm", 7 to "A'râf", 8 to "Enfâl", 9 to "Tevbe", 10 to "Yûnus",
    11 to "Hûd", 12 to "Yûsuf", 13 to "Ra'd", 14 to "İbrâhîm", 15 to "Hicr",
    16 to "Nahl", 17 to "İsrâ", 18 to "Kehf", 19 to "Meryem", 20 to "Tâhâ",
    21 to "Enbiyâ", 22 to "Hac", 23 to "Mü'minûn", 24 to "Nûr", 25 to "Furkân",
    26 to "Şuarâ", 27 to "Neml", 28 to "Kasas", 29 to "Ankebût", 30 to "Rûm",
    31 to "Lokmân", 32 to "Secde", 33 to "Ahzâb", 34 to "Sebe", 35 to "Fâtır",
    36 to "Yâsîn", 37 to "Sâffât", 38 to "Sâd", 39 to "Zümer", 40 to "Mü'min (Gâfir)",
    41 to "Fussilet", 42 to "Şûrâ", 43 to "Zuhruf", 44 to "Duhân", 45 to "Câsiye",
    46 to "Ahkâf", 47 to "Muhammed", 48 to "Fetih", 49 to "Hucurât", 50 to "Kâf",
    51 to "Zâriyât", 52 to "Tûr", 53 to "Necm", 54 to "Kamer", 55 to "Rahmân",
    56 to "Vâkıa", 57 to "Hadîd", 58 to "Mücâdele", 59 to "Haşr", 60 to "Mümtehine",
    61 to "Saff", 62 to "Cuma", 63 to "Münâfikûn", 64 to "Tegâbün", 65 to "Talâk",
    66 to "Tahrîm", 67 to "Mülk", 68 to "Kalem", 69 to "Hâkka", 70 to "Meâric",
    71 to "Nûh", 72 to "Cin", 73 to "Müzzemmil", 74 to "Müddessir", 75 to "Kıyâme",
    76 to "İnsân", 77 to "Mürselât", 78 to "Nebe", 79 to "Nâziât", 80 to "Abese",
    81 to "Tekvîr", 82 to "İnfitâr", 83 to "Mutaffifîn", 84 to "İnşikâk", 85 to "Bürûc",
    86 to "Târık", 87 to "A'lâ", 88 to "Gâşiye", 89 to "Fecr", 90 to "Beled",
    91 to "Şems", 92 to "Leyl", 93 to "Duhâ", 94 to "İnşirâh", 95 to "Tîn",
    96 to "Alak", 97 to "Kadir", 98 to "Beyyine", 99 to "Zilzâl", 100 to "Âdiyât",
    101 to "Kâria", 102 to "Tekâsür", 103 to "Asr", 104 to "Hümeze", 105 to "Fîl",
    106 to "Kureyş", 107 to "Mâûn", 108 to "Kevser", 109 to "Kâfirûn", 110 to "Nasr",
    111 to "Tebbet (Mesed)", 112 to "İhlâs", 113 to "Felak", 114 to "Nâs"
)

val englishSurahNamesMap = mapOf(
    1 to "Al-Faatiha", 2 to "Al-Baqara", 3 to "Aal-i-Imraan", 4 to "An-Nisaa", 5 to "Al-Maaida",
    6 to "Al-An'aam", 7 to "Al-A'raaf", 8 to "Al-Anfaal", 9 to "At-Tawba", 10 to "Yunus",
    11 to "Hud", 12 to "Yusuf", 13 to "Ar-Ra'd", 14 to "Ibrahim", 15 to "Al-Hijr",
    16 to "An-Nahl", 17 to "Al-Israa", 18 to "Al-Kahf", 19 to "Maryam", 20 to "Taa-Haa",
    21 to "Al-Anbiyaa", 22 to "Al-Hajj", 23 to "Al-Muminoon", 24 to "An-Noor", 25 to "Al-Furqaan",
    26 to "Ash-Shu'araa", 27 to "An-Naml", 28 to "Al-Qasas", 29 to "Al-Ankaboot", 30 to "Ar-Room",
    31 to "Luqman", 32 to "As-Sajda", 33 to "Al-Ahzaab", 34 to "Saba", 35 to "Faatir",
    36 to "Yaseen", 37 to "As-Saaffaat", 38 to "Saad", 39 to "Az-Zumar", 40 to "Ghafir",
    41 to "Fussilat", 42 to "Ash-Shura", 43 to "Az-Zukhruf", 44 to "Ad-Dukhaan", 45 to "Al-Jaathiya",
    46 to "Al-Ahqaf", 47 to "Muhammad", 48 to "Al-Fath", 49 to "Al-Hujuraat", 50 to "Qaaf",
    51 to "Adh-Dhaariyat", 52 to "At-Tur", 53 to "An-Najm", 54 to "Al-Qamar", 55 to "Ar-Rahmaan",
    56 to "Al-Waaqia", 57 to "Al-Hadid", 58 to "Al-Mujaadila", 59 to "Al-Hashr", 60 to "Al-Mumtahana",
    61 to "As-Saff", 62 to "Al-Jumu'a", 63 to "Al-Munaafiqoon", 64 to "At-Taghaabun", 65 to "At-Talaaq",
    66 to "At-Tahrim", 67 to "Al-Mulk", 68 to "Al-Qalam", 69 to "Al-Haaqqa", 70 to "Al-Ma'aarij",
    71 to "Nooh", 72 to "Al-Jinn", 73 to "Al-Muzzammil", 74 to "Al-Muddaththir", 75 to "Al-Qiyaama",
    76 to "Al-Insaan", 77 to "Al-Mursalaat", 78 to "An-Naba", 79 to "An-Naazi'aat", 80 to "Abasa",
    81 to "At-Takwir", 82 to "Al-Infitaar", 83 to "Al-Mutaffifin", 84 to "Al-Inshiqaaq", 85 to "Al-Burooj",
    86 to "At-Taariq", 87 to "Al-A'laa", 88 to "Al-Ghaashiya", 89 to "Al-Fajr", 90 to "Al-Balad",
    91 to "Ash-Shams", 92 to "Al-Lail", 93 to "Ad-Dhuhaa", 94 to "Ash-Sharh", 95 to "At-Tin",
    96 to "Al-Alaq", 97 to "Al-Qadr", 98 to "Al-Bayyina", 99 to "Az-Zalzala", 100 to "Al-Aadiyaat",
    101 to "Al-Qaari'a", 102 to "At-Takaathur", 103 to "Al-Asr", 104 to "Al-Humaza", 105 to "Al-Fil",
    106 to "Quraish", 107 to "Al-Maa'un", 108 to "Al-Kawthar", 109 to "Al-Kaafiroon", 110 to "An-Nasr",
    111 to "Al-Masad", 112 to "Al-Ikhlaas", 113 to "Al-Falaq", 114 to "An-Naas"
)

@Composable
fun getSurahDisplayName(number: Int, fallbackEnglishName: String = ""): String {
    val isTurkish = androidx.compose.ui.text.intl.Locale.current.language.startsWith("tr", ignoreCase = true)
    return if (isTurkish) {
        surahNamesMap[number] ?: fallbackEnglishName
    } else {
        englishSurahNamesMap[number] ?: fallbackEnglishName
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SurahDetailScreen(
    detail: SurahDetail,
    onBack: () -> Unit,
    onSurahSelected: (Int) -> Unit = {}
) {
    val audioPlayer = rememberAudioPlayer()
    var activePlayingIndex by remember { mutableStateOf<Int?>(null) }
    var showArabic by remember { mutableStateOf(true) }
    var showTransliteration by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }

    var arabicFontSize by remember { mutableFloatStateOf(26f) }
    var transliterationFontSize by remember { mutableFloatStateOf(15f) }
    var translationFontSize by remember { mutableFloatStateOf(16f) }

    val listState = rememberLazyListState()
    val cormorantFont = getCormorantFontFamily()

    val currentNumber = detail.surah.number
    val prevNumber = currentNumber - 1
    val nextNumber = currentNumber + 1
    val hasPrev = prevNumber >= 1
    val hasNext = nextNumber <= 114

    fun playAyahAtIndex(index: Int) {
        val ayah = detail.ayahs.getOrNull(index) ?: return
        val audioUrl = ayah.audioUrl
            ?: "https://cdn.islamic.network/quran/audio/128/ar.alafasy/${detail.surah.number}.mp3"
        activePlayingIndex = index
        audioPlayer.play(
            url = audioUrl,
            onCompletion = {
                val nextIndex = index + 1
                if (nextIndex < detail.ayahs.size) {
                    playAyahAtIndex(nextIndex)
                } else {
                    activePlayingIndex = null
                }
            }
        )
    }

    fun togglePlayAll() {
        if (activePlayingIndex != null) {
            audioPlayer.stop()
            activePlayingIndex = null
        } else {
            playAyahAtIndex(0)
        }
    }

    LaunchedEffect(activePlayingIndex) {
        if (activePlayingIndex != null) {
            listState.animateScrollToItem(activePlayingIndex!!)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar: Back Button, Title "Kur'an okuma", Bookmark Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(40.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(Res.string.quran_reading),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(40.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Surah Header Banner (Locale-aware Surah Name)
            val currentSurahName = getSurahDisplayName(detail.surah.number, detail.surah.englishName)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${formatNumber(detail.surah.number)} / ${stringResource(Res.string.surah_label)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = currentSurahName,
                        fontFamily = cormorantFont,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 36.sp
                    )
                    Text(
                        text = stringResource(
                            Res.string.revelation_info,
                            detail.surah.revelationType,
                            detail.surah.numberOfAyahs
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = detail.surah.arabicName,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD9B77A),
                    fontSize = 38.sp
                )
            }

            // Individual Layer Chips with Embedded Font Size Controls for EACH layer
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LayerChipWithSize(
                    title = stringResource(Res.string.arabic),
                    isSelected = showArabic,
                    onToggle = { showArabic = !showArabic },
                    fontSize = arabicFontSize,
                    onFontSizeChange = { arabicFontSize = it },
                    minSize = 18f,
                    maxSize = 44f
                )
                LayerChipWithSize(
                    title = stringResource(Res.string.quran_transliteration),
                    isSelected = showTransliteration,
                    onToggle = { showTransliteration = !showTransliteration },
                    fontSize = transliterationFontSize,
                    onFontSizeChange = { transliterationFontSize = it },
                    minSize = 11f,
                    maxSize = 28f
                )
                LayerChipWithSize(
                    title = stringResource(Res.string.quran_translation),
                    isSelected = showTranslation,
                    onToggle = { showTranslation = !showTranslation },
                    fontSize = translationFontSize,
                    onFontSizeChange = { translationFontSize = it },
                    minSize = 11f,
                    maxSize = 30f
                )
            }

            // Ayah Reader Card (PRESERVING User's Custom Card Layout)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(detail.ayahs) { index, ayah ->
                        val isPlayingThisAyah = activePlayingIndex == index

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .noRippleClickable {
                                    if (isPlayingThisAyah) {
                                        audioPlayer.stop()
                                        activePlayingIndex = null
                                    } else {
                                        playAyahAtIndex(index)
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isPlayingThisAyah) MaterialTheme.colorScheme.primaryContainer.copy(
                                alpha = 0.5f
                            ) else Color.Transparent
                        ) {
                            Box {
                                // Verse Number Badge
                                Text(
                                    modifier = Modifier.align(Alignment.TopCenter)
                                        .padding(top = 4.dp),
                                    text = "${ayah.numberInSurah}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Arabic Text (Right-aligned)
                                        if (showArabic) {
                                            Text(
                                                text = ayah.arabicText,
                                                style = QuranLargeStyle.copy(fontSize = arabicFontSize.sp),
                                                color = if (isPlayingThisAyah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        // Transliteration / Latin Script (Left-aligned)
                                        if (showTransliteration && ayah.transliteration.isNotBlank()) {
                                            Text(
                                                text = ayah.transliteration,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontSize = transliterationFontSize.sp
                                                ),
                                                fontStyle = FontStyle.Italic,
                                                color = MaterialTheme.colorScheme.primary,
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }

                                        // Translation / Meal (Left-aligned)
                                        if (showTranslation) {
                                            val translationText =
                                                ayah.turkishTranslation.ifBlank { ayah.englishTranslation }
                                            if (translationText.isNotBlank()) {
                                                Text(
                                                    text = translationText,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontSize = translationFontSize.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Start,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (index < detail.ayahs.size - 1) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }

            // Bottom Audio Player Card with Animated Audio Waveform
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFA5EDC9),
                            modifier = Modifier.size(44.dp)
                        ) {
                            IconButton(onClick = { togglePlayAll() }) {
                                Icon(
                                    imageVector = if (activePlayingIndex != null) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color(0xFF0B1310),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(Res.string.listen_surah, currentSurahName),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            // Animated Audio Waveform Bar
                            AudioWaveformIndicator(isPlaying = activePlayingIndex != null)
                        }
                    }
                }
            }

            // Dual Previous & Next Surah Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (hasPrev) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .noRippleClickable {
                                audioPlayer.stop()
                                activePlayingIndex = null
                                onSurahSelected(prevNumber)
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(Res.string.previous_surah),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = getSurahDisplayName(prevNumber),
                                    fontFamily = cormorantFont,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (hasNext) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .noRippleClickable {
                                audioPlayer.stop()
                                activePlayingIndex = null
                                onSurahSelected(nextNumber)
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(Res.string.next_surah),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = getSurahDisplayName(nextNumber),
                                    fontFamily = cormorantFont,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LayerChipWithSize(
    title: String,
    isSelected: Boolean,
    onToggle: () -> Unit,
    fontSize: Float,
    onFontSizeChange: (Float) -> Unit,
    minSize: Float = 12f,
    maxSize: Float = 40f
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.noRippleClickable { onToggle() }
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isSelected) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .size(20.dp)
                            .noRippleClickable {
                                onFontSizeChange((fontSize - 2f).coerceAtLeast(minSize))
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "-",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = "${fontSize.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .size(20.dp)
                            .noRippleClickable {
                                onFontSizeChange((fontSize + 2f).coerceAtMost(maxSize))
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "+",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioWaveformIndicator(isPlaying: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val barCount = 24
        for (i in 0 until barCount) {
            val heightAnim by infiniteTransition.animateFloat(
                initialValue = 4f,
                targetValue = if (isPlaying) (6f + (i * 7 % 14f)) else 4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 250 + (i * 40) % 350, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$i"
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(heightAnim.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            )
        }
    }
}

fun formatNumber(num: Int): String {
    return if (num < 10) "00$num" else if (num < 100) "0$num" else "$num"
}

@Preview(name = "Surah Detail Light")
@Composable
fun SurahDetailLightPreview() {
    val sampleDetail = SurahDetail(
        surah = Surah(1, "الفَاتِحَة", "Fâtiha", "Açılış", 7, "Mekke"),
        ayahs = listOf(
            Ayah(
                1,
                "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                "Bismillaahir Rahmaanir Raheem",
                "Rahmân ve Rahîm olan Allah'ın adıyla.",
                "In the name of Allah, the Entirely Merciful, the Especially Merciful."
            ),
            Ayah(
                2,
                "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                "Alhamdu lillaahi Rabbil 'aalameen",
                "Hamd, âlemlerin Rabbi olan Allah'a mahsustur.",
                "[All] praise is [due] to Allah, Lord of the worlds -"
            )
        )
    )
    NurTheme(darkTheme = false) {
        SurahDetailScreen(detail = sampleDetail, onBack = {})
    }
}

@Preview(name = "Surah Detail Dark")
@Composable
fun SurahDetailDarkPreview() {
    val sampleDetail = SurahDetail(
        surah = Surah(1, "الفَاتِحَة", "Fâtiha", "Açılış", 7, "Mekke"),
        ayahs = listOf(
            Ayah(
                1,
                "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                "Bismillaahir Rahmaanir Raheem",
                "Rahmân ve Rahîm olan Allah'ın adıyla.",
                "In the name of Allah, the Especially Merciful."
            )
        )
    )
    NurTheme(darkTheme = true) {
        SurahDetailScreen(detail = sampleDetail, onBack = {})
    }
}

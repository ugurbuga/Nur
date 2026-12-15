package com.ugurbuga.nur.data.repository

import com.ugurbuga.nur.data.model.*
import com.ugurbuga.nur.data.remote.AlQuranApi
import com.ugurbuga.nur.util.LocalSettings
import com.ugurbuga.nur.util.SettingsKeys

class QuranRepository(
    private val api: AlQuranApi = AlQuranApi()
) {
    private val staticSurahs = listOf(
        Surah(1, "الفَاتِحَة", "Al-Faatiha", "Fâtiha", 7, "Mekki"),
        Surah(2, "البَقَرَة", "Al-Baqara", "Bakara", 286, "Medeni"),
        Surah(3, "آل عِمْرَان", "Aal-i-Imraan", "Âl-i İmrân", 200, "Medeni"),
        Surah(4, "النِّسَاء", "An-Nisaa", "Nisâ", 176, "Medeni"),
        Surah(5, "المَائِدَة", "Al-Maaida", "Mâide", 120, "Medeni"),
        Surah(6, "الأَنْعَام", "Al-An'aam", "En'âm", 165, "Mekki"),
        Surah(7, "الأَعْرَاف", "Al-A'raaf", "A'râf", 206, "Mekki"),
        Surah(8, "الأَنْفَال", "Al-Anfaal", "Enfâl", 75, "Medeni"),
        Surah(9, "التَّوْبَة", "At-Tawba", "Tevbe", 129, "Medeni"),
        Surah(10, "يُونُس", "Yunus", "Yûnus", 109, "Mekki"),
        Surah(11, "هُود", "Hud", "Hûd", 123, "Mekki"),
        Surah(12, "يُوسُف", "Yusuf", "Yûsuf", 111, "Mekki"),
        Surah(13, "الرَّعْد", "Ar-Ra'd", "Ra'd", 43, "Medeni"),
        Surah(14, "إِبْرَاهِيم", "Ibrahim", "İbrâhîm", 52, "Mekki"),
        Surah(15, "الحِجْر", "Al-Hijr", "Hicr", 99, "Mekki"),
        Surah(16, "النَّحْل", "An-Nahl", "Nahl", 128, "Mekki"),
        Surah(17, "الإِسْرَاء", "Al-Israa", "İsrâ", 111, "Mekki"),
        Surah(18, "الكَهْف", "Al-Kahf", "Kehf", 110, "Mekki"),
        Surah(19, "مَرْيَم", "Maryam", "Meryem", 98, "Mekki"),
        Surah(20, "طه", "Taa-Haa", "Tâhâ", 135, "Mekki"),
        Surah(21, "الأَنْبِيَاء", "Al-Anbiyaa", "Enbiyâ", 112, "Mekki"),
        Surah(22, "الحَجّ", "Al-Hajj", "Hac", 78, "Medeni"),
        Surah(23, "المُؤْمِنُون", "Al-Muminoon", "Mü'minûn", 118, "Mekki"),
        Surah(24, "النُّور", "An-Noor", "Nûr", 64, "Medeni"),
        Surah(25, "الفُرْقَان", "Al-Furqaan", "Furkân", 77, "Mekki"),
        Surah(26, "الشُّعَرَاء", "Ash-Shu'araa", "Şuarâ", 227, "Mekki"),
        Surah(27, "النَّمْل", "An-Naml", "Neml", 93, "Mekki"),
        Surah(28, "القَصَص", "Al-Qasas", "Kasas", 88, "Mekki"),
        Surah(29, "العَنْكَبُوت", "Al-Ankaboot", "Ankebût", 69, "Mekki"),
        Surah(30, "الرُّوم", "Ar-Room", "Rûm", 60, "Mekki"),
        Surah(31, "لُقْمَان", "Luqman", "Lokmân", 34, "Mekki"),
        Surah(32, "السَّجْدَة", "As-Sajda", "Secde", 30, "Mekki"),
        Surah(33, "الأَحْزَاب", "Al-Ahzaab", "Ahzâb", 73, "Medeni"),
        Surah(34, "سَبَأ", "Saba", "Sebe", 54, "Mekki"),
        Surah(35, "فَاطِر", "Faatir", "Fâtır", 45, "Mekki"),
        Surah(36, "يس", "Yaseen", "Yâsîn", 83, "Mekki"),
        Surah(37, "الصَّافَّات", "As-Saaffaat", "Sâffât", 182, "Mekki"),
        Surah(38, "ص", "Saad", "Sâd", 88, "Mekki"),
        Surah(39, "الزُّمَر", "Az-Zumar", "Zümer", 75, "Mekki"),
        Surah(40, "غَافِر", "Ghafir", "Mü'min (Gâfir)", 85, "Mekki"),
        Surah(41, "فُصِّلَت", "Fussilat", "Fussilet", 54, "Mekki"),
        Surah(42, "الشُّورَى", "Ash-Shura", "Şûrâ", 53, "Mekki"),
        Surah(43, "الزُّخْرُف", "Az-Zukhruf", "Zuhruf", 89, "Mekki"),
        Surah(44, "الدُّخَان", "Ad-Dukhaan", "Duhân", 59, "Mekki"),
        Surah(45, "الجاثِيَة", "Al-Jaathiya", "Câsiye", 37, "Mekki"),
        Surah(46, "الأَحْكَاف", "Al-Ahqaf", "Ahkâf", 35, "Mekki"),
        Surah(47, "مُحَمَّد", "Muhammad", "Muhammed", 38, "Medeni"),
        Surah(48, "الفَتْح", "Al-Fath", "Fetih", 29, "Medeni"),
        Surah(49, "الحُجُرَات", "Al-Hujuraat", "Hucurât", 18, "Medeni"),
        Surah(50, "ق", "Qaaf", "Kâf", 45, "Mekki"),
        Surah(51, "الذَّاريَات", "Adh-Dhaariyat", "Zâriyât", 60, "Mekki"),
        Surah(52, "الطُّور", "At-Tur", "Tûr", 49, "Mekki"),
        Surah(53, "النَّجْم", "An-Najm", "Necm", 62, "Mekki"),
        Surah(54, "القَمَر", "Al-Qamar", "Kamer", 55, "Mekki"),
        Surah(55, "الرَّحْمَٰن", "Ar-Rahmaan", "Rahmân", 78, "Medeni"),
        Surah(56, "الوَاقِعَة", "Al-Waaqia", "Vâkıa", 96, "Mekki"),
        Surah(57, "الحَدِيد", "Al-Hadid", "Hadîd", 29, "Medeni"),
        Surah(58, "المُجَادلَة", "Al-Mujaadila", "Mücâdele", 22, "Medeni"),
        Surah(59, "الحَشْر", "Al-Hashr", "Haşr", 24, "Medeni"),
        Surah(60, "المُمْتَحَنَة", "Al-Mumtahana", "Mümtehine", 13, "Medeni"),
        Surah(61, "الصَّفّ", "As-Saff", "Saff", 14, "Medeni"),
        Surah(62, "الجُمُعَة", "Al-Jumu'a", "Cuma", 11, "Medeni"),
        Surah(63, "المُنافِقُون", "Al-Munaafiqoon", "Münâfikûn", 11, "Medeni"),
        Surah(64, "التَّغَابُن", "At-Taghaabun", "Tegâbün", 18, "Medeni"),
        Surah(65, "الطَّلاق", "At-Talaaq", "Talâk", 12, "Medeni"),
        Surah(66, "التَّحْرِيم", "At-Tahrim", "Tahrîm", 12, "Medeni"),
        Surah(67, "المُلْك", "Al-Mulk", "Mülk", 30, "Mekki"),
        Surah(68, "القَلَم", "Al-Qalam", "Kalem", 52, "Mekki"),
        Surah(69, "الحَاقَّة", "Al-Haaqqa", "Hâkka", 52, "Mekki"),
        Surah(70, "المَعَارِج", "Al-Ma'aarij", "Meâric", 44, "Mekki"),
        Surah(71, "نُوح", "Nooh", "Nûh", 28, "Mekki"),
        Surah(72, "الجِنّ", "Al-Jinn", "Cin", 28, "Mekki"),
        Surah(73, "المُزَّمِّل", "Al-Muzzammil", "Müzzemmil", 20, "Mekki"),
        Surah(74, "المُدَّثِّر", "Al-Muddaththir", "Müddessir", 56, "Mekki"),
        Surah(75, "القِيَامَة", "Al-Qiyaama", "Kıyâme", 40, "Mekki"),
        Surah(76, "الإِنْسَان", "Al-Insaan", "İnsân", 31, "Medeni"),
        Surah(77, "المُرْسَلَات", "Al-Mursalaat", "Mürselât", 50, "Mekki"),
        Surah(78, "النَّبَأ", "An-Naba", "Nebe", 40, "Mekki"),
        Surah(79, "النَّازِعَات", "An-Naazi'aat", "Nâziât", 46, "Mekki"),
        Surah(80, "عَبَسَ", "Abasa", "Abese", 42, "Mekki"),
        Surah(81, "التَّكْوِير", "At-Takwir", "Tekvîr", 29, "Mekki"),
        Surah(82, "الإِنْفِطَار", "Al-Infitaar", "İnfitâr", 19, "Mekki"),
        Surah(83, "المُطَفِّفِين", "Al-Mutaffifin", "Mutaffifîn", 36, "Mekki"),
        Surah(84, "الإِنْشِقَاق", "Al-Inshiqaaq", "İnşikâk", 25, "Mekki"),
        Surah(85, "بُرُوج", "Al-Burooj", "Bürûc", 22, "Mekki"),
        Surah(86, "الطَّارِق", "At-Taariq", "Târık", 17, "Mekki"),
        Surah(87, "الأَعْلَى", "Al-A'laa", "A'lâ", 19, "Mekki"),
        Surah(88, "الغَاشِيَة", "Al-Ghaashiya", "Gâşiye", 26, "Mekki"),
        Surah(89, "الفَجْر", "Al-Fajr", "Fecr", 30, "Mekki"),
        Surah(90, "البَلَد", "Al-Balad", "Beled", 20, "Mekki"),
        Surah(91, "الشَّمْس", "Ash-Shams", "Şems", 15, "Mekki"),
        Surah(92, "اللَّيْل", "Al-Lail", "Leyl", 21, "Mekki"),
        Surah(93, "الضُّحَى", "Ad-Dhuhaa", "Duhâ", 11, "Mekki"),
        Surah(94, "الشَّرْح", "Ash-Sharh", "İnşirâh", 8, "Mekki"),
        Surah(95, "التِّين", "At-Tin", "Tîn", 8, "Mekki"),
        Surah(96, "العَلَق", "Al-Alaq", "Alak", 19, "Mekki"),
        Surah(97, "القَدْر", "Al-Qadr", "Kadir", 5, "Mekki"),
        Surah(98, "البَيِّنَة", "Al-Bayyina", "Beyyine", 8, "Medeni"),
        Surah(99, "الزَّلْزَلَة", "Az-Zalzala", "Zilzâl", 8, "Medeni"),
        Surah(100, "العَادِيَات", "Al-Aadiyaat", "Âdiyât", 11, "Mekki"),
        Surah(101, "القَارِعَة", "Al-Qaari'a", "Kâria", 11, "Mekki"),
        Surah(102, "التَّكَاثُر", "At-Takaathur", "Tekâsür", 8, "Mekki"),
        Surah(103, "العَصْر", "Al-Asr", "Asr", 3, "Mekki"),
        Surah(104, "الهُمَزَة", "Al-Humaza", "Hümeze", 9, "Mekki"),
        Surah(105, "الفِيل", "Al-Fil", "Fîl", 5, "Mekki"),
        Surah(106, "قُرَيْش", "Quraish", "Kureyş", 4, "Mekki"),
        Surah(107, "المَاعُون", "Al-Maa'un", "Mâûn", 7, "Mekki"),
        Surah(108, "الكَوْثَر", "Al-Kawthar", "Kevser", 3, "Mekki"),
        Surah(109, "الكَافِرُون", "Al-Kaafiroon", "Kâfirûn", 6, "Mekki"),
        Surah(110, "النَّصْر", "An-Nasr", "Nasr", 3, "Medeni"),
        Surah(111, "المَسَد", "Al-Masad", "Tebbet (Mesed)", 5, "Mekki"),
        Surah(112, "الإِخْلَاص", "Al-Ikhlaas", "İhlâs", 4, "Mekki"),
        Surah(113, "الفَلَق", "Al-Falaq", "Felak", 5, "Mekki"),
        Surah(114, "النَّاس", "An-Naas", "Nâs", 6, "Mekki")
    )

    fun getSurahs(): List<Surah> {
        return staticSurahs
    }

    suspend fun getSurahDetail(surahNumber: Int): SurahDetail {
        val staticSurah = staticSurahs.firstOrNull { it.number == surahNumber } ?: staticSurahs.first()
        val editions = try {
            api.getSurahDetailWithEditions(surahNumber, "quran-uthmani,en.transliteration,tr.diyanet,en.sahih")
        } catch (e: Exception) {
            emptyList()
        }
        val arabicEdition = editions.firstOrNull { it.edition.identifier == "quran-uthmani" } ?: editions.firstOrNull()
        val transliterationEdition = editions.firstOrNull { it.edition.identifier == "en.transliteration" }
        val turkishEdition = editions.firstOrNull { it.edition.identifier == "tr.diyanet" }
        val englishEdition = editions.firstOrNull { it.edition.identifier == "en.sahih" }

        val surahInfo = Surah(
            number = staticSurah.number,
            arabicName = staticSurah.arabicName,
            englishName = staticSurah.englishName,
            translationName = staticSurah.translationName,
            numberOfAyahs = staticSurah.numberOfAyahs,
            revelationType = staticSurah.revelationType
        )

        val ayahs = if (arabicEdition != null) {
            arabicEdition.ayahs.mapIndexed { index, arabicAyah ->
                val trans = transliterationEdition?.ayahs?.getOrNull(index)?.text ?: ""
                val trAyah = turkishEdition?.ayahs?.getOrNull(index)?.text ?: ""
                val enAyah = englishEdition?.ayahs?.getOrNull(index)?.text ?: ""
                val globalAyahNumber = arabicAyah.number
                val audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalAyahNumber.mp3"

                Ayah(
                    numberInSurah = arabicAyah.numberInSurah,
                    arabicText = arabicAyah.text,
                    transliteration = trans,
                    turkishTranslation = trAyah,
                    englishTranslation = enAyah,
                    audioUrl = audioUrl
                )
            }
        } else {
            emptyList()
        }

        return SurahDetail(surah = surahInfo, ayahs = ayahs)
    }

    private fun formatDailyVerseReference(surahNumber: Int?, fallbackTitle: String, fallbackRef: String, ayahNumber: Int?): String {
        val staticSurah = surahNumber?.let { num -> staticSurahs.firstOrNull { it.number == num } }
            ?: staticSurahs.firstOrNull { surah ->
                surah.englishName.equals(fallbackTitle, ignoreCase = true) ||
                surah.translationName.equals(fallbackTitle, ignoreCase = true) ||
                fallbackRef.contains(surah.englishName, ignoreCase = true) ||
                fallbackRef.contains(surah.translationName, ignoreCase = true)
            }

        return if (staticSurah != null && ayahNumber != null) {
            "${staticSurah.translationName} ${staticSurah.number}:$ayahNumber"
        } else if (staticSurah != null) {
            val ayahStr = fallbackRef.replace("[^0-9]".toRegex(), " ").trim().split("\\s+".toRegex()).lastOrNull().orEmpty()
            if (ayahStr.isNotBlank()) "${staticSurah.translationName} ${staticSurah.number}:$ayahStr" else staticSurah.translationName
        } else {
            fallbackRef
        }
    }

    suspend fun fetchDailyVerse(): DailyContent? {
        val todayStr = (kotlin.time.Clock.System.now().toEpochMilliseconds() / (1000 * 60 * 60 * 24)).toString()
        val settings = LocalSettings()

        val savedDate = settings.getString(SettingsKeys.KEY_DAILY_VERSE_DATE)
        val savedArabic = settings.getString(SettingsKeys.KEY_DAILY_VERSE_ARABIC)
        val savedTurkish = settings.getString(SettingsKeys.KEY_DAILY_VERSE_TURKISH)
        val savedEnglish = settings.getString(SettingsKeys.KEY_DAILY_VERSE_ENGLISH)
        val savedReference = settings.getString(SettingsKeys.KEY_DAILY_VERSE_REFERENCE)
        val savedTitle = settings.getString(SettingsKeys.KEY_DAILY_VERSE_TITLE)
        val savedSource = settings.getString(SettingsKeys.KEY_DAILY_VERSE_SOURCE)
        val savedId = settings.getString(SettingsKeys.KEY_DAILY_VERSE_ID)
        val savedSurahNum = settings.getString(SettingsKeys.KEY_DAILY_VERSE_SURAH_NUM)?.toIntOrNull()
        val savedAyahNum = settings.getString(SettingsKeys.KEY_DAILY_VERSE_AYAH_NUM)?.toIntOrNull()

        if (savedDate == todayStr && !savedArabic.isNullOrEmpty()) {
            val formattedRef = formatDailyVerseReference(savedSurahNum, savedTitle.orEmpty(), savedReference.orEmpty(), savedAyahNum)
            return DailyContent(
                id = savedId.orEmpty().ifBlank { "daily_verse_saved" },
                type = DailyContentType.VERSE,
                title = savedTitle.orEmpty(),
                arabicText = savedArabic,
                transliteration = null,
                turkishText = savedTurkish.orEmpty(),
                englishText = savedEnglish.orEmpty(),
                source = savedSource.orEmpty(),
                reference = formattedRef,
                date = todayStr,
                category = null,
                surahNumber = savedSurahNum,
                ayahNumber = savedAyahNum
            )
        }

        return try {
            val editions = api.getRandomAyahWithEditions("quran-uthmani,tr.diyanet,en.sahih")
            val arabic = editions.firstOrNull { it.edition.identifier == "quran-uthmani" }
            val turkish = editions.firstOrNull { it.edition.identifier == "tr.diyanet" }
            val english = editions.firstOrNull { it.edition.identifier == "en.sahih" }
            val surahNum = arabic?.surah?.number ?: 1
            val ayahNum = arabic?.numberInSurah ?: 1
            val surahName = arabic?.surah?.englishName ?: turkish?.surah?.englishName ?: ""
            val surahArabicName = arabic?.surah?.name ?: ""

            val trSurah = staticSurahs.firstOrNull { it.number == surahNum }
            val trSurahName = trSurah?.translationName ?: surahName
            val refStr = "$trSurahName $surahNum:$ayahNum"

            val content = DailyContent(
                id = "daily_verse_${arabic?.number ?: 1}",
                type = DailyContentType.VERSE,
                title = trSurahName,
                arabicText = arabic?.text.orEmpty(),
                transliteration = null,
                turkishText = turkish?.text.orEmpty(),
                englishText = english?.text.orEmpty(),
                source = surahArabicName,
                reference = refStr,
                date = todayStr,
                category = null,
                surahNumber = surahNum,
                ayahNumber = ayahNum
            )

            settings.putString(SettingsKeys.KEY_DAILY_VERSE_DATE, todayStr)
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_ID, content.id)
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_TITLE, content.title)
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_SOURCE, content.source.orEmpty())
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_ARABIC, content.arabicText)
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_TURKISH, content.turkishText)
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_ENGLISH, content.englishText)
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_REFERENCE, content.reference.orEmpty())
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_SURAH_NUM, surahNum.toString())
            settings.putString(SettingsKeys.KEY_DAILY_VERSE_AYAH_NUM, ayahNum.toString())

            content
        } catch (e: Exception) {
            if (!savedArabic.isNullOrEmpty()) {
                val formattedRef = formatDailyVerseReference(savedSurahNum, savedTitle.orEmpty(), savedReference.orEmpty(), savedAyahNum)
                DailyContent(
                    id = savedId.orEmpty().ifBlank { "daily_verse_fallback" },
                    type = DailyContentType.VERSE,
                    title = savedTitle.orEmpty(),
                    arabicText = savedArabic,
                    transliteration = null,
                    turkishText = savedTurkish.orEmpty(),
                    englishText = savedEnglish.orEmpty(),
                    source = savedSource.orEmpty(),
                    reference = formattedRef,
                    date = todayStr,
                    category = null,
                    surahNumber = savedSurahNum,
                    ayahNumber = savedAyahNum
                )
            } else {
                null
            }
        }
    }
}

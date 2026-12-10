package com.ugurbuga.nur.data.repository

import com.ugurbuga.nur.data.model.*
import com.ugurbuga.nur.data.remote.AlQuranApi
import com.ugurbuga.nur.util.LocalSettings

class QuranRepository(
    private val api: AlQuranApi = AlQuranApi()
) {
    private val staticSurahs = listOf(
        Surah(1, "الفَاتِحَة", "Fâtiha", "Al-Faatiha", 7, "Mekki"),
        Surah(2, "البَقَرَة", "Bakara", "Al-Baqara", 286, "Medeni"),
        Surah(3, "آل عِمْرَان", "Âl-i İmrân", "Aal-i-Imraan", 200, "Medeni"),
        Surah(4, "النِّسَاء", "Nisâ", "An-Nisaa", 176, "Medeni"),
        Surah(5, "المَائِدَة", "Mâide", "Al-Maaida", 120, "Medeni"),
        Surah(6, "الأَنْعَام", "En'âm", "Al-An'aam", 165, "Mekki"),
        Surah(7, "الأَعْرَاف", "A'râf", "Al-A'raaf", 206, "Mekki"),
        Surah(8, "الأَنْفَال", "Enfâl", "Al-Anfaal", 75, "Medeni"),
        Surah(9, "التَّوْبَة", "Tevbe", "At-Tawba", 129, "Medeni"),
        Surah(10, "يُونُس", "Yûnus", "Yunus", 109, "Mekki"),
        Surah(11, "هُود", "Hûd", "Hud", 123, "Mekki"),
        Surah(12, "يُوسُف", "Yûsuf", "Yusuf", 111, "Mekki"),
        Surah(13, "الرَّعْد", "Ra'd", "Ar-Ra'd", 43, "Medeni"),
        Surah(14, "إِبْرَاهِيم", "İbrâhîm", "Ibrahim", 52, "Mekki"),
        Surah(15, "الحِجْر", "Hicr", "Al-Hijr", 99, "Mekki"),
        Surah(16, "النَّحْل", "Nahl", "An-Nahl", 128, "Mekki"),
        Surah(17, "الإِسْرَاء", "İsrâ", "Al-Israa", 111, "Mekki"),
        Surah(18, "الكَهْف", "Kehf", "Al-Kahf", 110, "Mekki"),
        Surah(19, "مَرْيَم", "Meryem", "Maryam", 98, "Mekki"),
        Surah(20, "طه", "Tâhâ", "Taa-Haa", 135, "Mekki"),
        Surah(21, "الأَنْبِيَاء", "Enbiyâ", "Al-Anbiyaa", 112, "Mekki"),
        Surah(22, "الحَجّ", "Hac", "Al-Hajj", 78, "Medeni"),
        Surah(23, "المُؤْمِنُون", "Mü'minûn", "Al-Muminoon", 118, "Mekki"),
        Surah(24, "النُّور", "Nûr", "An-Noor", 64, "Medeni"),
        Surah(25, "الفُرْقَان", "Furkân", "Al-Furqaan", 77, "Mekki"),
        Surah(26, "الشُّعَرَاء", "Şuarâ", "Ash-Shu'araa", 227, "Mekki"),
        Surah(27, "النَّمْل", "Neml", "An-Naml", 93, "Mekki"),
        Surah(28, "القَصَص", "Kasas", "Al-Qasas", 88, "Mekki"),
        Surah(29, "العَنْكَبُوت", "Ankebût", "Al-Ankaboot", 69, "Mekki"),
        Surah(30, "الرُّوم", "Rûm", "Ar-Room", 60, "Mekki"),
        Surah(31, "لُقْمَان", "Lokmân", "Luqman", 34, "Mekki"),
        Surah(32, "السَّجْدَة", "Secde", "As-Sajda", 30, "Mekki"),
        Surah(33, "الأَحْزَاب", "Ahzâb", "Al-Ahzaab", 73, "Medeni"),
        Surah(34, "سَبَأ", "Sebe", "Saba", 54, "Mekki"),
        Surah(35, "فَاطِر", "Fâtır", "Faatir", 45, "Mekki"),
        Surah(36, "يس", "Yâsîn", "Yaseen", 83, "Mekki"),
        Surah(37, "الصَّافَّات", "Sâffât", "As-Saaffaat", 182, "Mekki"),
        Surah(38, "ص", "Sâd", "Saad", 88, "Mekki"),
        Surah(39, "الزُّمَر", "Zümer", "Az-Zumar", 75, "Mekki"),
        Surah(40, "غَافِر", "Mü'min (Gâfir)", "Ghafir", 85, "Mekki"),
        Surah(41, "فُصِّلَت", "Fussilet", "Fussilat", 54, "Mekki"),
        Surah(42, "الشُّورَى", "Şûrâ", "Ash-Shura", 53, "Mekki"),
        Surah(43, "الزُّخْرُف", "Zuhruf", "Az-Zukhruf", 89, "Mekki"),
        Surah(44, "الدُّخَان", "Duhân", "Ad-Dukhaan", 59, "Mekki"),
        Surah(45, "الجاثِيَة", "Câsiye", "Al-Jaathiya", 37, "Mekki"),
        Surah(46, "الأَحْكَاف", "Ahkâf", "Al-Ahqaf", 35, "Mekki"),
        Surah(47, "مُحَمَّد", "Muhammed", "Muhammad", 38, "Medeni"),
        Surah(48, "الفَتْح", "Fetih", "Al-Fath", 29, "Medeni"),
        Surah(49, "الحُجُرَات", "Hucurât", "Al-Hujuraat", 18, "Medeni"),
        Surah(50, "ق", "Kâf", "Qaaf", 45, "Mekki"),
        Surah(51, "الذَّاريَات", "Zâriyât", "Adh-Dhaariyat", 60, "Mekki"),
        Surah(52, "الطُّور", "Tûr", "At-Tur", 49, "Mekki"),
        Surah(53, "النَّجْم", "Necm", "An-Najm", 62, "Mekki"),
        Surah(54, "القَمَر", "Kamer", "Al-Qamar", 55, "Mekki"),
        Surah(55, "الرَّحْمَٰن", "Rahmân", "Ar-Rahmaan", 78, "Medeni"),
        Surah(56, "الوَاقِعَة", "Vâkıa", "Al-Waaqia", 96, "Mekki"),
        Surah(57, "الحَدِيد", "Hadîd", "Al-Hadid", 29, "Medeni"),
        Surah(58, "المُجَادلَة", "Mücâdele", "Al-Mujaadila", 22, "Medeni"),
        Surah(59, "الحَشْر", "Haşr", "Al-Hashr", 24, "Medeni"),
        Surah(60, "المُمْتَحَنَة", "Mümtehine", "Al-Mumtahana", 13, "Medeni"),
        Surah(61, "الصَّفّ", "Saff", "As-Saff", 14, "Medeni"),
        Surah(62, "الجُمُعَة", "Cuma", "Al-Jumu'a", 11, "Medeni"),
        Surah(63, "المُنافِقُون", "Münâfikûn", "Al-Munaafiqoon", 11, "Medeni"),
        Surah(64, "التَّغَابُن", "Tegâbün", "At-Taghaabun", 18, "Medeni"),
        Surah(65, "الطَّلاق", "Talâk", "At-Talaaq", 12, "Medeni"),
        Surah(66, "التَّحْرِيم", "Tahrîm", "At-Tahrim", 12, "Medeni"),
        Surah(67, "المُلْك", "Mülk", "Al-Mulk", 30, "Mekki"),
        Surah(68, "القَلَم", "Kalem", "Al-Qalam", 52, "Mekki"),
        Surah(69, "الحَاقَّة", "Hâkka", "Al-Haaqqa", 52, "Mekki"),
        Surah(70, "المَعَارِج", "Meâric", "Al-Ma'aarij", 44, "Mekki"),
        Surah(71, "نُوح", "Nûh", "Nooh", 28, "Mekki"),
        Surah(72, "الجِنّ", "Cin", "Al-Jinn", 28, "Mekki"),
        Surah(73, "المُزَّمِّل", "Müzzemmil", "Al-Muzzammil", 20, "Mekki"),
        Surah(74, "المُدَّثِّر", "Müddessir", "Al-Muddaththir", 56, "Mekki"),
        Surah(75, "القِيَامَة", "Kıyâme", "Al-Qiyaama", 40, "Mekki"),
        Surah(76, "الإINSَان", "İnsân", "Al-Insaan", 31, "Medeni"),
        Surah(77, "المُرْسَلَات", "Mürselât", "Al-Mursalaat", 50, "Mekki"),
        Surah(78, "النَّبَأ", "Nebe", "An-Naba", 40, "Mekki"),
        Surah(79, "النَّازِعَات", "Nâziât", "An-Naazi'aat", 46, "Mekki"),
        Surah(80, "عَبَسَ", "Abese", "Abasa", 42, "Mekki"),
        Surah(81, "التَّكْوِير", "Tekvîr", "At-Takwir", 29, "Mekki"),
        Surah(82, "الإِنْفِطَار", "İnfitâr", "Al-Infitaar", 19, "Mekki"),
        Surah(83, "المُطَفِّفِين", "Mutaffifîn", "Al-Mutaffifin", 36, "Mekki"),
        Surah(84, "الإِنْشِقَاق", "İnşikâk", "Al-Inshiqaaq", 25, "Mekki"),
        Surah(85, "بُرُوج", "Bürûc", "Al-Burooj", 22, "Mekki"),
        Surah(86, "الطَّارِق", "Târık", "At-Taariq", 17, "Mekki"),
        Surah(87, "الأَعْلَى", "A'lâ", "Al-A'laa", 19, "Mekki"),
        Surah(88, "الغَاشِيَة", "Gâşiye", "Al-Ghaashiya", 26, "Mekki"),
        Surah(89, "الفَجْر", "Fecr", "Al-Fajr", 30, "Mekki"),
        Surah(90, "البَلَد", "Beled", "Al-Balad", 20, "Mekki"),
        Surah(91, "الشَّمْس", "Şems", "Ash-Shams", 15, "Mekki"),
        Surah(92, "اللَّيْل", "Leyl", "Al-Lail", 21, "Mekki"),
        Surah(93, "الضُّحَى", "Duhâ", "Ad-Dhuhaa", 11, "Mekki"),
        Surah(94, "الشَّرْح", "İnşirâh", "Ash-Sharh", 8, "Mekki"),
        Surah(95, "التِّين", "Tîn", "At-Tin", 8, "Mekki"),
        Surah(96, "العَلَق", "Alak", "Al-Alaq", 19, "Mekki"),
        Surah(97, "القَدْر", "Kadir", "Al-Qadr", 5, "Mekki"),
        Surah(98, "البَيِّنَة", "Beyyine", "Al-Bayyina", 8, "Medeni"),
        Surah(99, "الزَّلْزَلَة", "Zilzâl", "Az-Zalzala", 8, "Medeni"),
        Surah(100, "العَادِيَات", "Âdiyât", "Al-Aadiyaat", 11, "Mekki"),
        Surah(101, "القَارِعَة", "Kâria", "Al-Qaari'a", 11, "Mekki"),
        Surah(102, "التَّكَاثُر", "Tekâsür", "At-Takaathur", 8, "Mekki"),
        Surah(103, "العَصْر", "Asr", "Al-Asr", 3, "Mekki"),
        Surah(104, "الهُمَزَة", "Hümeze", "Al-Humaza", 9, "Mekki"),
        Surah(105, "الفِيل", "Fîl", "Al-Fil", 5, "Mekki"),
        Surah(106, "قُرَيْش", "Kureyş", "Quraish", 4, "Mekki"),
        Surah(107, "المَاعُون", "Mâûn", "Al-Maa'un", 7, "Mekki"),
        Surah(108, "الكَوْثَر", "Kevser", "Al-Kawthar", 3, "Mekki"),
        Surah(109, "الكَافِرُون", "Kâfirûn", "Al-Kaafiroon", 6, "Mekki"),
        Surah(110, "النَّصْر", "Nasr", "An-Nasr", 3, "Medeni"),
        Surah(111, "المَسَد", "Tebbet (Mesed)", "Al-Masad", 5, "Mekki"),
        Surah(112, "الإِخْلَاص", "İhlâs", "Al-Ikhlaas", 4, "Mekki"),
        Surah(113, "الفَلَق", "Felak", "Al-Falaq", 5, "Mekki"),
        Surah(114, "النَّاس", "Nâs", "An-Naas", 6, "Mekki")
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

    suspend fun fetchDailyVerse(): DailyContent? {
        val todayStr = (kotlin.time.Clock.System.now().toEpochMilliseconds() / (1000 * 60 * 60 * 24)).toString()
        val settings = LocalSettings()

        val savedDate = settings.getString("daily_verse_date")
        val savedArabic = settings.getString("daily_verse_arabic")
        val savedTurkish = settings.getString("daily_verse_turkish")
        val savedEnglish = settings.getString("daily_verse_english")
        val savedReference = settings.getString("daily_verse_reference")
        val savedTitle = settings.getString("daily_verse_title")
        val savedSource = settings.getString("daily_verse_source")
        val savedId = settings.getString("daily_verse_id")

        if (savedDate == todayStr && !savedArabic.isNullOrEmpty()) {
            return DailyContent(
                id = savedId ?: "daily_verse_saved",
                type = DailyContentType.VERSE,
                title = savedTitle ?: "",
                arabicText = savedArabic,
                transliteration = null,
                turkishText = savedTurkish ?: "",
                englishText = savedEnglish ?: "",
                source = savedSource ?: "",
                reference = savedReference ?: "",
                date = todayStr,
                category = null
            )
        }

        return try {
            val editions = api.getRandomAyahWithEditions("quran-uthmani,tr.diyanet,en.sahih")
            val arabic = editions.firstOrNull { it.edition.identifier == "quran-uthmani" }
            val turkish = editions.firstOrNull { it.edition.identifier == "tr.diyanet" }
            val english = editions.firstOrNull { it.edition.identifier == "en.sahih" }
            val surahName = arabic?.surah?.englishName ?: turkish?.surah?.englishName ?: ""
            val surahArabicName = arabic?.surah?.name ?: ""
            val ayahNum = arabic?.numberInSurah ?: 1
            val refStr = if (surahName.isNotBlank()) "$surahName $ayahNum. Ayet" else "Ayet $ayahNum"

            val content = DailyContent(
                id = "daily_verse_${arabic?.number ?: 1}",
                type = DailyContentType.VERSE,
                title = surahName,
                arabicText = arabic?.text ?: "",
                transliteration = null,
                turkishText = turkish?.text ?: "",
                englishText = english?.text ?: "",
                source = surahArabicName,
                reference = refStr,
                date = todayStr,
                category = null
            )

            settings.putString("daily_verse_date", todayStr)
            settings.putString("daily_verse_id", content.id)
            settings.putString("daily_verse_title", content.title)
            settings.putString("daily_verse_source", content.source ?: "")
            settings.putString("daily_verse_arabic", content.arabicText ?: "")
            settings.putString("daily_verse_turkish", content.turkishText ?: "")
            settings.putString("daily_verse_english", content.englishText ?: "")
            settings.putString("daily_verse_reference", content.reference ?: "")

            content
        } catch (e: Exception) {
            if (!savedArabic.isNullOrEmpty()) {
                DailyContent(
                    id = savedId ?: "daily_verse_fallback",
                    type = DailyContentType.VERSE,
                    title = savedTitle ?: "",
                    arabicText = savedArabic,
                    transliteration = null,
                    turkishText = savedTurkish ?: "",
                    englishText = savedEnglish ?: "",
                    source = savedSource ?: "",
                    reference = savedReference ?: "",
                    date = todayStr,
                    category = null
                )
            } else {
                null
            }
        }
    }

    suspend fun fetchDailyDua(): DailyContent? {
        return try {
            val editions = api.getAyahWithEditions("2:201")
            val arabic = editions.firstOrNull { it.edition.identifier == "quran-uthmani" }
            val turkish = editions.firstOrNull { it.edition.identifier == "tr.diyanet" }
            val english = editions.firstOrNull { it.edition.identifier == "en.sahih" }
            val surahName = arabic?.surah?.englishName ?: ""
            val surahArabicName = arabic?.surah?.name ?: ""

            DailyContent(
                id = "daily_dua_${arabic?.number ?: 201}",
                type = DailyContentType.DUA,
                title = surahName,
                arabicText = arabic?.text ?: "",
                transliteration = null,
                turkishText = turkish?.text ?: "",
                englishText = english?.text ?: "",
                source = surahArabicName,
                reference = "$surahName ${arabic?.numberInSurah ?: 201}. Ayet",
                date = null,
                category = "Günün Duası"
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun fetchDuas(): List<DuaItem> {
        val duaAyahReferences = listOf("2:201", "3:8", "7:23", "20:114", "20:25", "25:74", "14:41", "2:127")
        val list = mutableListOf<DuaItem>()
        duaAyahReferences.forEachIndexed { index, referenceStr ->
            try {
                val editions = api.getAyahWithEditions(referenceStr)
                val arabic = editions.firstOrNull { it.edition.identifier == "quran-uthmani" }
                val turkish = editions.firstOrNull { it.edition.identifier == "tr.diyanet" }
                val english = editions.firstOrNull { it.edition.identifier == "en.sahih" }
                val surahName = arabic?.surah?.englishName ?: ""
                val surahArabicName = arabic?.surah?.name ?: ""

                list.add(
                    DuaItem(
                        id = "${index + 1}",
                        title = "$surahName ${arabic?.numberInSurah ?: 1}",
                        category = surahName,
                        arabicText = arabic?.text ?: "",
                        transliteration = "",
                        turkishText = turkish?.text ?: "",
                        englishText = english?.text ?: "",
                        source = "$surahArabicName ($referenceStr)"
                    )
                )
            } catch (e: Exception) {
                // Skip failed item
            }
        }
        return list
    }
}

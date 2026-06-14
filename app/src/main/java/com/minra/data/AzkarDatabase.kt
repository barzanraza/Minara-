package com.minra.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AzkarEntity::class], version = 1, exportSchema = false)
abstract class AzkarDatabase : RoomDatabase() {
    abstract fun azkarDao(): AzkarDao

    companion object {
        @Volatile
        private var INSTANCE: AzkarDatabase? = null

        fun getDatabase(context: Context): AzkarDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AzkarDatabase::class.java,
                    "azkar_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun getPrepopulatedAzkar(): List<AzkarEntity> {
            return listOf(
                // Morning Azkar
                AzkarEntity(
                    category = "morning",
                    textAr = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ للهِ، وَالْحَمْدُ للهِ، لاَ إِلَهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
                    textKu = "بەیانیمان بەڕێکرد و پادشایەتی و دەسەڵات بوو بە هینی خودا، و سوپاس بۆ خودا. هیچ پەرستراوێک نییە بە حەق بێجگە لە ئەڵڵا، کە تاکی بێ هاوبەشە.",
                    textEn = "Asbahna wa-asbahal-mulku lillah, walhamdu lillah. La ilaha illallahu wahdahu la sharika lahu, lahul-mulku walahul-hamdu, wa huwa 'ala kulli shay'in qadir.",
                    translationAr = "أصبحنا وأصبح الملك لله والحمد لله وحده لا شريك له",
                    translationKu = "بەیانیمان کردەوە و مولکی خودا جێگیر بوو، سوپاس بۆ خودا کە تاکی بێ هاوبەشە و خاوەن دەسەڵاتی بێ سنوورە.",
                    translationEn = "We have reached the morning and at this very time all sovereignty belongs to Allah, praise be to Allah. None has the right to be worshipped except Allah alone, without partner.",
                    targetCount = 1
                ),
                AzkarEntity(
                    category = "morning",
                    textAr = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ",
                    textKu = "خودایە بە فەرمانی تۆ بەیانیمان کردەوە، و بە فەرمانی تۆ ئێوارەمان کردەوە، و بە فەرمانی تۆ دەژین، و بە فەرمانی تۆ دەمرین و گەڕانەوەش تەنها بۆ لای تۆیە.",
                    textEn = "Allahumma bika asbahna, wa bika amsayna, wa bika nahya, wa bika namutu wa ilaykan-nushur.",
                    translationAr = "دعاء الصباح لإثبات فضل الله في تسيير الأيام والآجال",
                    translationKu = "پاڵپشتی بە خودا لە دەستپێکی ڕۆژ تا کۆتایی ژیان و کۆچی دوایی.",
                    translationEn = "O Allah, by Your decree we have reached the morning, and by Your decree we have reached the evening, by Your decree we live, and by Your decree we die, and unto You is the resurrection.",
                    targetCount = 1
                ),
                AzkarEntity(
                    category = "morning",
                    textAr = "أَعُوذُ بِاللهِ مِنَ الشَّيْطَانِ الرَّجِيمِ: (اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ...)",
                    textKu = "پەنا دەگرم بە خودا لە شەیتانی دەرکراو: (ئەڵڵا، هیچ پەرستراوێک نییە بێجگە لەو، کە هەمیشە زیندوو و ڕاگرە... - ئایەتی الکرسي)",
                    textEn = "A'udhu billahi minash-shaytanir-rajim: (Allahu la ilaha illa Huwal-Hayyul-Qayyum... - Ayat al-Kursi)",
                    translationAr = "آية الكرسي - أعظم آية في كتاب الله لحفظ المسلم",
                    translationKu = "ئایەتی الکرسي بۆ پاراستنی بڕوادار لە هەموو شەڕ و تاقیکردنەوەیەک.",
                    translationEn = "Ayat al-Kursi (The Verse of the Throne): Allah! There is no deity but Him, the Ever Living, the Sustainer of all existence...",
                    targetCount = 1
                ),
                AzkarEntity(
                    category = "morning",
                    textAr = "سُبْحَانَ اللهِ وَبِحَمْدِهِ",
                    textKu = "پاک و بێگەردی و سوپاسگوزاری بۆ خودای گەورەیە.",
                    textEn = "Subhanallahi wa bihamdih",
                    translationAr = "من قالها مائة مرة حطت خطاياه وإن كانت مثل زبد البحر",
                    translationKu = "هەرکەسێک سەد جار بیڵێت سەرجەم تاوانەکانی دەسڕێنەوە تەنانەت ئەگەر وەک کەفی دەریاش بێت.",
                    translationEn = "Glory be to Allah and pristine praise. (Whoever says this 100 times will have their sins forgiven even if they are like the foam of the sea.)",
                    targetCount = 100
                ),
                AzkarEntity(
                    category = "morning",
                    textAr = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
                    textKu = "ئەی هەمیشە زیندووی بێ نیاز، بە ڕەحمەت و بەزەیی تۆ هاوار دەکەم و داوای یارمەتی دەکەم؛ هەموو کارەکانم چاک بکە و بۆ چاوتروکانێکیش خۆم نەسپێریتە دەست نەفسی خۆم.",
                    textEn = "Ya Hayyu Ya Qayyumu bi-rahmatika astaghithu aslih li sha'ni kullahu wa la takilni ila nafsi tarfata 'ayn.",
                    translationAr = "دعاء تفويض الأمر لله وإصلاح الشأن",
                    translationKu = "تەسلیمکردنی سەرجەم کارەکان و پاراستنی دڵ و مێشک بە ڕەحمەتی ئیلاهی.",
                    translationEn = "O Ever Living, O Sustainer, by Your mercy I seek assistance. Rectify for me all of my affairs and do not leave me to myself, even for the blink of an eye.",
                    targetCount = 3
                ),

                // Evening Azkar
                AzkarEntity(
                    category = "evening",
                    textAr = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ للهِ، وَالْحَمْدُ للهِ، لاَ إِلَهَ إِلاَّ اللهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
                    textKu = "ئێوارەمان بەڕێکرد و پادشایەتی و دەسەڵات بوو بە هینی خودا، و سوپاس بۆ خودا. هیچ پەرستراوێک نییە بە حەق بێجگە لە ئەڵڵا، تاکی بێ هاوبەشە.",
                    textEn = "Amsayna wa-amsal-mulku lillah, walhamdu lillah. La ilaha illallahu wahdahu la sharika lahu, lahul-mulku walahul-hamdu, wa huwa 'ala kulli shay'in qadir.",
                    translationAr = "أذان المساء وإقرار التوحيد والملك لله",
                    translationKu = "سوپاس بۆ خودا لە کۆتایی ڕۆژدا و دانپێدانان بە تەوحید و گەورەیی خودا.",
                    translationEn = "We have reached the evening and at this very time all sovereignty belongs to Allah, praise be to Allah. None has the right to be worshipped except Allah alone, without partner.",
                    targetCount = 1
                ),
                AzkarEntity(
                    category = "evening",
                    textAr = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ وَإِلَيْكَ الْمَصِيرُ",
                    textKu = "خودایە بە فەرمانی تۆ ئێوارەمان بەسەربرد، و بە فەرمانی تۆ بەیانیمان کردەوە، و بە فەرمانی تۆ دەژین، و بە فەرمانی تۆ دەمرین و سەرەنجامیش هەر بەرەو لای تۆیە.",
                    textEn = "Allahumma bika amsayna, wa bika asbahna, wa bika nahya, wa bika namutu wa ilaykal-masir.",
                    translationAr = "دعاء المساء والرجوع والإنابة إلى الله",
                    translationKu = "گەرانەوە و سەرەنجام بۆ لای لێبووردە و بە خشندە.",
                    translationEn = "O Allah, by Your decree we have reached the evening, and by Your decree we reached the morning, by Your decree we live, and by Your decree we die, and unto You is the destination.",
                    targetCount = 1
                ),
                AzkarEntity(
                    category = "evening",
                    textAr = "أَعُوذُ بِكَلِمَاتِ اللهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
                    textKu = "پەنا دەگرم بە وشە بە پێز و تەواوەکانی خودا لە شەڕ و خراپەی هەرچی بەدی هێناوە و دروستی کردووە.",
                    textEn = "A'udhu bi-kalimatillahit-tammati min sharri ma khalaq.",
                    translationAr = "حراسة ربانية من لدغات الهوام والشرور مجرب ومذكور",
                    translationKu = "پاراستنی زاتی خودا لە هەموو بوونەوەر و تووشبوونێکی ناخۆش لە شەودا.",
                    translationEn = "I seek refuge in the perfect words of Allah from the evil of what He has created. (Three times in the evening protects from harm).",
                    targetCount = 3
                ),
                AzkarEntity(
                    category = "evening",
                    textAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
                    textKu = "خودایە دروود و سڵاو بنێرە بۆ سەر پێغەمبەرەکەمان محمد (صلى الله عليه وسلم).",
                    textEn = "Allahumma salli wa sallim 'ala nabiyyina Muhammad.",
                    translationAr = "من صلى عليّ عشراً حين يصبح وعشراً حين يمسي أدركته شفاعتي",
                    translationKu = "کەسێک کە بەیانیان دە جار و ئێواران دە جار دروود بنێرێت، تکاکاریم دەگاتێ.",
                    translationEn = "O Allah, send prayers and peace upon our Prophet Muhammad. (Whoever does so 10 times morning/evening will receive my intercession).",
                    targetCount = 10
                ),

                // Sleep Azkar
                AzkarEntity(
                    category = "sleep",
                    textAr = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
                    textKu = "پەروەردگارم، هەر بە ناوی تۆوە تەنیشتم دانا، و هەر بە ناوی تۆشەوە بەرزی دەکەمەوە (هەڵدەستم)؛ ئەگەر هۆشت لێم بوو و ڕۆحم کێشرا ئەوا بەزەییت پێیدا بێتەوە، و ئەگەر ناردتەوە (دووبارە ژیانم پێ کایەوە) بیپارێزە بەوەی کە بەندە ساڵحەکەنتی پێ دەپارێزیت.",
                    textEn = "Bismika Rabbi wad'tu janbi, wa bika arfa'uh. Fa-in amsakta nafsi farhamha, wa in arsaltaha fahfazha bima tahfazu bihi 'ibadakas-salihin.",
                    translationAr = "تسليم الروح للبارئ قبل النوم والتوكل التام",
                    translationKu = "پاراستنی ڕۆح پاش خەوتن بە فەرمانی خودای گەورە.",
                    translationEn = "In Your name, my Lord, I lay down my side, and by You I raise it. If You take my soul, then have mercy upon it, and if You send it back, then protect it as You protect Your righteous servants.",
                    targetCount = 1
                ),
                AzkarEntity(
                    category = "sleep",
                    textAr = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
                    textKu = "خودایە لە سزای خۆت بپارێزم لەو ڕۆژەی کە بەندەکانت زیندوو دەکەیتەوە و کۆدەکەیتەوە.",
                    textEn = "Allahumma qini 'adhabaka yawma tab'athu 'ibadak.",
                    translationAr = "يقال ثلاث مرات عند النوم للأمن من العذاب",
                    translationKu = "سێ جار دەوترێت پێش خەوتن بۆ پاراستن لە گڕی دۆزەخ و سزاکانی.",
                    translationEn = "O Allah, save me from Your punishment on the Day You resurrect Your servants. (Three times before sleeping).",
                    targetCount = 3
                ),
                AzkarEntity(
                    category = "prayer",
                    textAr = "أَسْتَغْفِرُ اللهَ (ثَلاثَاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالإِكْرَامِ",
                    textKu = "داوای لێخۆشبوون لە خوا دەکەم (سێ جار)، خودایە تۆ سەلامەتیت و سەلامەتیش لە تۆوەیە، پیرۆز و بەرزی ئەی خاوەن گەورەیی و ڕێز.",
                    textEn = "Astaghfirullah (three times). Allahumma Antas-Salam wa minkas-salam, tabarakta ya dhal-jalali wal-ikram.",
                    translationAr = "الاستغفار والسلام والطلب البركة والرضوان بعد الصلاة المفروضة",
                    translationKu = "داوای لێخۆشبوون و سەلامەتی دوای تەواوبوونی نوێژی فەرز.",
                    translationEn = "Seeking forgiveness and peace immediately after finishing the obligatory prayer.",
                    targetCount = 1
                ),
                AzkarEntity(
                    category = "prayer",
                    textAr = "لَا إِلَهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ",
                    textKu = "هیچ پەرستراوێک نییە بە حەق بێجگە لە ئەڵڵا، تاکی بێ هاوبەشە، پادشایەتی و ستایش هەر بۆ ئەوە، و ئەو بەسەر هەموو شتێکدا بەدەسەڵاتە. هیچ دەسەڵات و هێزێک نییە تەنها بە یارمەتی خودا نەبێت.",
                    textEn = "La ilaha illallahu wahdahu la sharika lahu, lahul-mulku walahul-hamdu, wa huwa 'ala kulli shay'in qadir. La hawla wa la quwwata illa billah.",
                    translationAr = "تهليل وتعظيم وتبرؤ من الحول والقوة إلا بالله بعد الصلاة",
                    translationKu = "گەورەکردنی جەلالەتی خودا و بەتاڵبوونەوە لە هەموو هێزێک بێجگە لە هێزی خودا.",
                    translationEn = "Declaring the Oneness of Allah and turning all power and strength to Him after prayers.",
                    targetCount = 1
                )
            )
        }
    }
}

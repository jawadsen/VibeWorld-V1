package com.vibeworld.app.data.repository

import com.vibeworld.app.data.model.CoinPack
import com.vibeworld.app.data.model.GiftItem
import com.vibeworld.app.data.model.HostProfile
import com.vibeworld.app.data.model.LedgerEntry

object DemoRepository {
    var memberCoins: Int = 1250
    var hostVideoRate: Int = 100
    var hostVoiceRate: Int = 25

    val hosts = listOf(
        HostProfile("h1", "سارة", 25, "المغرب", "🇲🇦", "العربية • الفرنسية", "مصممة", "أبحث عن علاقة جادة وزواج مبني على الاحترام والتفاهم.", 4.9, 100, 25),
        HostProfile("h2", "ياسمين", 24, "الجزائر", "🇩🇿", "العربية • الفرنسية", "مهندسة", "أحب السفر والثقافات المختلفة وأبحث عن شريك حياة.", 4.8, 100, 25),
        HostProfile("h3", "مريم", 26, "مصر", "🇪🇬", "العربية • الإنجليزية", "طبيبة", "شخصية هادئة ومستعدة لبناء أسرة مستقرة.", 4.9, 80, 20),
        HostProfile("h4", "ليلى", 23, "تونس", "🇹🇳", "العربية • الفرنسية", "معلمة", "متفائلة وأبحث عن تعارف جاد يؤدي للزواج.", 4.7, 90, 20),
        HostProfile("h5", "نور", 26, "المغرب", "🇲🇦", "العربية • الفرنسية • الإنجليزية", "مهندسة معمارية", "مهندسة معمارية أبحث عن شريك حياة جاد ومسؤول.", 4.8, 100, 25),
        HostProfile("h6", "فاطمة", 27, "مصر", "🇪🇬", "العربية", "محاسبة", "أبحث عن شريك متدين ومحترم.", 4.8, 60, 15)
    )

    val gifts = listOf(
        GiftItem("g1", "🌹", "Rose", 10),
        GiftItem("g2", "❤️", "Heart", 20),
        GiftItem("g3", "🧸", "Bear", 50),
        GiftItem("g4", "👑", "Crown", 100),
        GiftItem("g5", "💎", "Diamond", 200),
        GiftItem("g6", "⭐", "Star", 500),
        GiftItem("g7", "💐", "Bouquet", 2000),
        GiftItem("g8", "💍", "Ring", 5000)
    )

    val coinPacks = listOf(
        CoinPack("p1", 500, "$4.99"),
        CoinPack("p2", 1200, "$9.99", "Popular"),
        CoinPack("p3", 3000, "$19.99"),
        CoinPack("p4", 6500, "$39.99", "+500")
    )

    val ledger = listOf(
        LedgerEntry("Google Play", "2026/12/25", "+1,000", true),
        LedgerEntry("Video Call", "2026/12/24", "-150", false),
        LedgerEntry("Rose Gift", "2026/12/22", "-20", false)
    )
}

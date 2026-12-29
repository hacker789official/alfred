package com.alfred.shared.membership

object Creator {
    const val NAME = "Arnav Rana"
    const val GITHUB = "https://github.com/hacker789official"
}

object Perks {
    val premium =
        listOf(
            "Unlimited song downloads", "Host Listen Together rooms", "Supporter badge", "Violet, Midnight and Emerald themes",
            "Supporter profile frame", "Violet, Midnight and Emerald app icons", "Extra lyrics themes", "Extra sleep timer presets",
            "Shareable listening cards", "Your name in release thank-yous",
        )
    val luxuryOnly =
        listOf(
            "Whole-playlist downloads", "Custom room codes", "Priority room server", "Founder badge",
            "Crimson and Founder Gold themes", "Crimson and Founder Gold app icons", "Animated player backgrounds", "Founder profile frame",
            "Cloud backup", "Library sync across devices", "Early beta builds", "Wall of Fame listing",
            "Vote on new features", "Priority support",
        )
    val luxury = premium + luxuryOnly
}

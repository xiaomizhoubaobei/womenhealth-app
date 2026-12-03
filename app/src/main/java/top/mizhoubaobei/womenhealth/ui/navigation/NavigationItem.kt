package top.mizhoubaobei.womenhealth.ui.navigation

import top.mizhoubaobei.womenhealth.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationItem(val route: String, val titleResId: Int, val icon: ImageVector) {
    object Home : NavigationItem("home", R.string.nav_home, Icons.Default.Home)
    object Calendar : NavigationItem("calendar", R.string.nav_calendar, Icons.Default.DateRange)
    object Tracker : NavigationItem("tracker", R.string.nav_tracker, Icons.Default.Favorite)
    object Analysis : NavigationItem("analysis", R.string.nav_analysis, Icons.Default.Analytics)
    object Settings : NavigationItem("settings", R.string.nav_settings, Icons.Default.Settings)
}

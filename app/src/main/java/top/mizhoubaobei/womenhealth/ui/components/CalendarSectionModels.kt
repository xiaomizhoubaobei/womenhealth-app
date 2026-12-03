package top.mizhoubaobei.womenhealth.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class ParentPhaseData(
    val title: String,
    val hormoneMessage: String,
    val conceptionText: String,
    val healthActivities: List<Pair<String, String>>,
    val phaseIcon: ImageVector,
    val containerBg: Color
)

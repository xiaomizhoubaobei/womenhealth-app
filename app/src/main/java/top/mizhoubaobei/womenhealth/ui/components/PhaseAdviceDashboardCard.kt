package top.mizhoubaobei.womenhealth.ui.components
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import top.mizhoubaobei.womenhealth.ui.components.ParentPhaseData
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun PhaseAdviceDashboardCard(
    date: LocalDate,
    records: List<PeriodRecord>,
    analysis: CycleAnalysis,
    modifier: Modifier = Modifier
) {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val dateStr = date.format(formatter)
    
    val manualRecord = records.find { rec ->
        val start = rec.startDate
        val end = rec.endDate ?: start.plusDays(analysis.avgPeriodLength.toLong() - 1)
        !date.isBefore(start) && !date.isAfter(end)
    }

    val phaseData = if (manualRecord != null) {
        val daysIn = ChronoUnit.DAYS.between(manualRecord.startDate, date).toInt() + 1
        val title = "🩸 行经第 ${daysIn} 天 (深层排毒护理期)"
        val hormone = "雌激素(Estrogen)与孕酮(Progesterone)均处于周期最低谷。子宫内膜剥落，体内前列腺素水平较高，易引发炎症反应及痛经疲惫。"
        val conception = "🥚 绝对安全期：排卵停止，无受孕风险"
        val activities = listOf(
            "驱寒保暖" to "使用热水袋温敷小腹（关元穴、气海穴），饮用生姜红糖水加速经血顺畅排出，减少血块残留",
            "避免剧烈" to "暂停高强度有氧及倒立类瑜伽，可进行轻柔的舒缓拉伸",
            "补充铁质" to "饮食增加富含铁的红色肉类、菠菜或补血汤品，弥补失血虚弱"
        )
        val icon = Icons.Default.Opacity
        val bg = Color(0xFFFFF1F2)
        ParentPhaseData(title, hormone, conception, activities, icon, bg)
    } else {
        val nearestPrev = records.filter {
            it.startDate.isBefore(date)
        }.maxByOrNull {
            it.startDate
        }

        if (nearestPrev == null) {
            val title = "🌿 基础休整期"
            val hormone = "缺乏足够记录样本，当前默认呈现基础平稳生理态。"
            val conception = "⏳ 无法预测受孕概率"
            val activities = listOf(
                "继续记录" to "请持续记录至少2-3个周期以解锁高精度荷尔蒙分析算法"
            )
            val icon = Icons.Default.Pending
            val bg = Color(0xFFF8FAFC)
            ParentPhaseData(title, hormone, conception, activities, icon, bg)
        } else {
            val start = nearestPrev.startDate
            val daysDiff = ChronoUnit.DAYS.between(start, date).toInt()
            val cycleLength = analysis.avgCycleLength

            val predictedNextPeriod = start.plusDays(cycleLength.toLong())
            val ovulationDay = predictedNextPeriod.minusDays(14)

            when {
                date.isAfter(predictedNextPeriod.minusDays(3)) && date.isBefore(predictedNextPeriod.plusDays(3)) -> {
                    val title = "⚠️ 经前预测警戒期 (即将来潮)"
                    val hormone = "黄体萎缩导致孕酮和雌激素断崖式下跌。情绪中枢受极大干扰，容易暴躁、抑郁、失眠。机体抵抗力极弱。"
                    val conception = "🔒 安全期：极难受孕"
                    val activities = listOf(
                        "预备卫生巾" to "建议在随身包中准备好卫生巾，避免突袭",
                        "安抚情绪" to "多听舒缓音乐，避免做重大决策。不要与他人发生剧烈争执",
                        "早睡休整" to "晚上22:00前入睡，帮助肝脏解毒，减轻经前综合征(PMS)长痘发炎"
                    )
                    val icon = Icons.Default.WarningAmber
                    val bg = Color(0xFFFEF2F2)
                    ParentPhaseData(title, hormone, conception, activities, icon, bg)
                }
                date == ovulationDay -> {
                    val title = "🌟 排卵峰值日 (黄金受孕窗口)"
                    val hormone = "黄体生成素(LH)达到极致峰值，促使成熟卵子从卵巢破裂排出。雌激素达到顶峰，女性魅力散发最高值。"
                    val conception = "🔥 极高易孕期：一年中最容易怀孕的时刻！"
                    val activities = listOf(
                        "备孕同房" to "若有备孕计划，请安排在此刻同房，成功率极高",
                        "避孕严控" to "若无计划，必须采取最高规格避孕措施，安全期计算在此刻完全失效",
                        "活力运动" to "身体代谢处于极佳状态，可安排力量训练、塑形和高难度瑜伽"
                    )
                    val icon = Icons.Default.Star
                    val bg = Color(0xFFEEF2FF)
                    ParentPhaseData(title, hormone, conception, activities, icon, bg)
                }
                date.isAfter(ovulationDay.minusDays(4)) && date.isBefore(ovulationDay.plusDays(2)) -> {
                    val title = "🌸 排卵黄金期 (身体最美阶段)"
                    val hormone = "雌激素(Estrogen)急速攀升，皮肤光泽紧致，水油平衡极佳。白带呈现蛋清样拉丝状以辅助精子存活。"
                    val conception = "💓 易孕危险期：精子可在体内等待卵子结合"
                    val activities = listOf(
                        "高效护肤" to "皮肤吸收力极强，是使用抗老精华、美白面膜的最佳黄金期",
                        "优质高蛋白" to "多吃鱼肉、鸡蛋、豆类等优质蛋白，呵护内膜平稳长厚",
                        "私处温养" to "坚持棉质透气衣物，沐浴水温保持温和，避免化学洗剂刺激"
                    )
                    val icon = Icons.Default.Spa
                    val bg = Color(0xFFEFF6FF)
                    ParentPhaseData(title, hormone, conception, activities, icon, bg)
                }
                else -> {
                    val title = "🌿 基础卵泡稳态期 (机体修复休整)"
                    val hormone = "孕酮(Progesterone)逐渐主导，乳房及小腹温润。内皮细胞平稳再生，身心代谢平缓沉静。"
                    val conception = "🍵 备孕静息期：受孕概率较低且温和"
                    val activities = listOf(
                        "温肾安神" to "睡前按摩三阴交、太溪穴或涌泉穴，调节经前气血平衡",
                        "少糖控盐" to "清淡饮食，减少盐分摄入以避免经前四肢、面部酸胀水肿",
                        "适温保养" to "保持充足的热水、热汤温食，暖宫蓄力以平稳迎接下个循环"
                    )
                    val icon = Icons.Default.Favorite
                    val bg = Color(0xFFF0FDF4)
                    ParentPhaseData(title, hormone, conception, activities, icon, bg)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(phaseData.containerBg.copy(alpha = 0.55f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = phaseData.phaseIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "📅 ${date.year}年${date.monthValue}月${date.dayOfMonth}日",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (manualRecord != null) "当前实录" else "基于统计分析预测",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = phaseData.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "🧬 生理激素：${phaseData.hormoneMessage}",
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                .padding(8.dp)
        ) {
            Text(
                text = phaseData.conceptionText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "📋 推荐本日生理呵护行动：",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        phaseData.healthActivities.forEach { (actionTitle, actionDesc) ->
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(6.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = actionTitle,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = actionDesc,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

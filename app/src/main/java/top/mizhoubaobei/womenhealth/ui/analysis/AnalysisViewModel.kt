package top.mizhoubaobei.womenhealth.ui.analysis

import android.content.Context
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.mizhoubaobei.womenhealth.data.database.PeriodDao
import top.mizhoubaobei.womenhealth.domain.model.PhaseSymptomStats
import top.mizhoubaobei.womenhealth.domain.model.SymptomAnalysisResult
import top.mizhoubaobei.womenhealth.domain.model.SymptomInsight
import top.mizhoubaobei.womenhealth.domain.usecase.CalculateCycleAnalysisUseCase
import top.mizhoubaobei.womenhealth.domain.util.getPhaseForDate
import top.mizhoubaobei.womenhealth.data.api.SparkWssClient
import top.mizhoubaobei.womenhealth.BuildConfig
import android.util.Log
import android.util.Base64
import top.mizhoubaobei.womenhealth.utils.NativeSecure
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject


@HiltViewModel
class AnalysisViewModel @Inject constructor(
    private val periodDao: PeriodDao,
    private val calculateCycleAnalysisUseCase: CalculateCycleAnalysisUseCase,
    private val sparkWssClient: SparkWssClient,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _analysisResult = MutableStateFlow<SymptomAnalysisResult?>(null)
    val analysisResult: StateFlow<SymptomAnalysisResult?> = _analysisResult

    init {
        analyzeData()
    }

    fun analyzeData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val records = periodDao.getAllRecordsDirect()
                if (records.isEmpty()) {
                    _analysisResult.value = SymptomAnalysisResult(emptyList(), emptyList())
                    return@withContext
                }

                val analysis = calculateCycleAnalysisUseCase(records, LocalDate.now())
                val sharedPrefs = SecurePrefs.get(context, "lumin_core_prefs")
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

                val phaseMap = mutableMapOf<String, PhaseStatsBuilder>()
                val phases = listOf("月经期", "卵泡期", "易孕期", "黄体期")
                phases.forEach { phaseMap[it] = PhaseStatsBuilder(it) }

                // Scan past 180 days
                for (i in 0..180) {
                    val date = LocalDate.now().minusDays(i.toLong())
                    val phase = getPhaseForDate(date, records, analysis)
                    
                    val builder = phaseMap[phase]
                    if (builder != null) {
                        builder.totalDays++
                        
                        val dateKey = date.format(formatter)
                        val symptomsStr = sharedPrefs.getString("daily_symptoms_$dateKey", "") ?: ""
                        if (symptomsStr.isNotBlank() && !symptomsStr.contains("无明显不适") && !symptomsStr.contains("无症状")) {
                            symptomsStr.split(",").forEach { s ->
                                val clean = s.trim()
                                if (clean.isNotEmpty()) {
                                    builder.symptoms[clean] = (builder.symptoms[clean] ?: 0) + 1
                                }
                            }
                        }

                        val moodsStr = sharedPrefs.getString("daily_moods_$dateKey", "") ?: ""
                        if (moodsStr.isNotBlank() && !moodsStr.contains("平静")) {
                            moodsStr.split(",").forEach { m ->
                                val clean = m.trim()
                                if (clean.isNotEmpty()) {
                                    builder.moods[clean] = (builder.moods[clean] ?: 0) + 1
                                }
                            }
                        }
                    }
                }

                val phaseStatsList = phaseMap.values.map {
                    PhaseSymptomStats(
                        phaseName = it.phaseName,
                        totalDaysInPhase = it.totalDays,
                        symptomCounts = it.symptoms,
                        moodCounts = it.moods
                    )
                }

                // Generate Insights
                val insights = mutableListOf<SymptomInsight>()
                val allSymptoms = phaseStatsList.flatMap { it.symptomCounts.keys }.toSet()
                
                for (sym in allSymptoms) {
                    var dominantPhase = ""
                    var maxRate = 0f
                    
                    for (stats in phaseStatsList) {
                        if (stats.totalDaysInPhase > 0) {
                            val count = stats.symptomCounts[sym] ?: 0
                            val rate = count.toFloat() / stats.totalDaysInPhase
                            if (rate > maxRate) {
                                maxRate = rate
                                dominantPhase = stats.phaseName
                            }
                        }
                    }

                    if (maxRate > 0.05f) { // Lowered threshold so some insights appear with little data
                        val suggestion = when (sym) {
                            "痛经", "腹胀" -> "建议在${dominantPhase}注意腹部保暖，避免生冷，可饮用热姜茶缓解。"
                            "头胀", "头痛" -> "可能与${dominantPhase}激素波动有关，注意保证充足睡眠，适度进行头部按摩。"
                            "乳房胀痛" -> "这是${dominantPhase}常见的生理反应，建议穿着宽松舒适的无钢圈内衣。"
                            "疲惫", "腰酸" -> "身体在发出休息信号，建议在${dominantPhase}减少剧烈运动，泡脚有助于放松。"
                            "排卵痛", "白带拉丝" -> "这是排卵期特有的正常生理指征，保持清洁卫生即可。"
                            "粉刺" -> "受${dominantPhase}皮脂腺分泌旺盛影响，注意精简护肤和清淡饮食。"
                            else -> "在${dominantPhase}较容易出现此症状，请注意休息调养。"
                        }
                        insights.add(SymptomInsight(sym, dominantPhase, maxRate, suggestion))
                    }
                }
                
                val allMoods = phaseStatsList.flatMap { it.moodCounts.keys }.toSet()
                for (mood in allMoods) {
                    var dominantPhase = ""
                    var maxRate = 0f
                    
                    for (stats in phaseStatsList) {
                        if (stats.totalDaysInPhase > 0) {
                            val count = stats.moodCounts[mood] ?: 0
                            val rate = count.toFloat() / stats.totalDaysInPhase
                            if (rate > maxRate) {
                                maxRate = rate
                                dominantPhase = stats.phaseName
                            }
                        }
                    }

                    if (maxRate > 0.05f) {
                        val suggestion = when (mood) {
                            "焦虑", "郁闷", "敏感", "易怒" -> "${dominantPhase}由于激素水平急剧变化，容易情绪低落或敏感。这是身体的自然反应，不要对自己太苛刻，试着听听舒缓音乐或散步。"
                            "开朗" -> "${dominantPhase}是您的活力高峰期，心情大好！趁现在去社交或完成重要工作吧！"
                            else -> "您的情绪在${dominantPhase}波动明显，接纳当下的感受，好好爱自己。"
                        }
                        insights.add(SymptomInsight(mood, dominantPhase, maxRate, suggestion))
                    }
                }

                insights.sortByDescending { it.occurrenceRate }

                
                val finalInsights = insights.take(5)
                var aiSummary: String? = null
                
                top.mizhoubaobei.womenhealth.utils.CrashReporter.breadcrumb("AnalysisViewModel: 即将加载 native 库")
                val sparkAppId = NativeSecure.getAppId()
                top.mizhoubaobei.womenhealth.utils.CrashReporter.breadcrumb("AnalysisViewModel: native 库加载成功")
                
                val host = "spark-api.xf-yun.com"
                val path = "/v1.1/chat"
                
                val queryParams = NativeSecure.getAuthQuery(host, path)
                val authUrl = "wss://$host$path?$queryParams"
                
                if (sparkAppId.isNotEmpty() && authUrl.isNotEmpty() && finalInsights.isNotEmpty()) {
                    val promptBuilder = StringBuilder()
                    promptBuilder.append("你是一个专业的女性健康AI助手。请根据以下用户的近期生理期症状统计，给出一段温柔、关怀的综合健康建议（字数控制在150字以内）。\n")
                    finalInsights.forEach { 
                        promptBuilder.append("- 在【${it.dominantPhase}】经常出现【${it.symptom}】\n")
                    }
                    promptBuilder.append("请给出分析和建议：")
                    
                    // Initial result with empty summary
                    _analysisResult.value = SymptomAnalysisResult(phaseStatsList, finalInsights, "")
                    
                    try {
                        sparkWssClient.getCompletionsStream(sparkAppId, authUrl, promptBuilder.toString())
                            .collect { chunk ->
                                aiSummary = (aiSummary ?: "") + chunk
                                _analysisResult.value = _analysisResult.value?.copy(aiSummary = aiSummary)
                            }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Log.e("SparkAI", "Failed to get AI summary via WSS", e)
                        if (aiSummary.isNullOrEmpty()) {
                            _analysisResult.value = _analysisResult.value?.copy(aiSummary = "网络异常，未能获取AI建议。")
                        }
                    }
                } else {
                    _analysisResult.value = SymptomAnalysisResult(phaseStatsList, finalInsights, null)
                }

            }
        }
    }

    
    fun generateAiReport() {
        val currentResult = _analysisResult.value ?: return
        
        viewModelScope.launch(Dispatchers.IO) {
            _analysisResult.value = currentResult.copy(aiDeepReport = "")
            
            try {
                val sparkAppId = NativeSecure.getAppId()
                
                val host = "spark-api.xf-yun.com"
                val path = "/v1.1/chat"
                val queryParams = NativeSecure.getAuthQuery(host, path)
                val authUrl = "wss://$host$path?$queryParams"
                
                if (sparkAppId.isEmpty() || authUrl.isEmpty()) {
                    _analysisResult.value = _analysisResult.value?.copy(aiDeepReport = "请配置有效的讯飞星火 API Key。")
                    return@launch
                }

                val promptBuilder = StringBuilder()
                promptBuilder.append("你是一位资深的妇科健康专家和中医调理顾问。请根据以下用户长期的生理期统计数据，为她生成一份深度、个性化、包含详细调理建议的【深度周期分析报告】（字数约500-800字，要求排版清晰，结构分明）：\n\n")
                
                currentResult.phaseStats.forEach { stats ->
                    if (stats.totalDaysInPhase > 0) {
                        promptBuilder.append("【${stats.phaseName}】总记录天数: ${stats.totalDaysInPhase}天\n")
                        if (stats.symptomCounts.isNotEmpty()) promptBuilder.append(" - 常见症状: ${stats.symptomCounts}\n")
                        if (stats.moodCounts.isNotEmpty()) promptBuilder.append(" - 常见心情: ${stats.moodCounts}\n")
                    }
                }
                
                promptBuilder.append("\n请包括以下内容：\n1. 整体周期健康评估\n2. 症状与激素波动的关联解析\n3. 针对性的饮食与作息建议\n4. 心理调适与运动指南\n")

                var currentText = ""
                sparkWssClient.getCompletionsStream(sparkAppId, authUrl, promptBuilder.toString())
                    .collect { chunk ->
                        currentText += chunk
                        _analysisResult.value = _analysisResult.value?.copy(aiDeepReport = currentText)
                    }
                
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("SparkAI", "Failed to generate report", e)
                val currentText = _analysisResult.value?.aiDeepReport ?: ""
                if (currentText.isEmpty()) {
                    _analysisResult.value = _analysisResult.value?.copy(aiDeepReport = "生成报告失败，请检查网络连接或 API 配置。")
                } else {
                    _analysisResult.value = _analysisResult.value?.copy(aiDeepReport = currentText + "\n[生成中断]")
                }
            }
        }
    }

    private class PhaseStatsBuilder(val phaseName: String) {
        var totalDays: Int = 0
        val symptoms = mutableMapOf<String, Int>()
        val moods = mutableMapOf<String, Int>()
    }
}

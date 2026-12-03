package top.mizhoubaobei.womenhealth.ui.navigation
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import top.mizhoubaobei.womenhealth.ui.home.HomeViewModel
import top.mizhoubaobei.womenhealth.ui.home.HomeScreen
import top.mizhoubaobei.womenhealth.ui.calendar.CalendarViewModel
import top.mizhoubaobei.womenhealth.ui.screens.CalendarScreen
import top.mizhoubaobei.womenhealth.ui.screens.SettingsScreen
import top.mizhoubaobei.womenhealth.ui.screens.TrackerScreen
import top.mizhoubaobei.womenhealth.ui.analysis.AnalysisScreen
import top.mizhoubaobei.womenhealth.ui.tracker.TrackerViewModel

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val homeViewModel: HomeViewModel = hiltViewModel()
    val analysisResource by homeViewModel.analysis.collectAsStateWithLifecycle()
    val currentMode by homeViewModel.currentMode.collectAsStateWithLifecycle()

    when (val resource = analysisResource) {
        is Resource.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "数据加载中，请稍候... ✨",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        is Resource.Error -> {
            Box(
                modifier = modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "错误",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = resource.message,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        is Resource.Success -> {
            val analysis = resource.data
            AppNavHost(
                analysis = analysis,
                currentMode = currentMode,
                onUpdateMode = { homeViewModel.updateMode(it) },
                modifier = modifier
            )
        }
    }
}

@Composable
fun AppNavHost(
    analysis: CycleAnalysis,
    currentMode: String,
    onUpdateMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val calendarViewModel: CalendarViewModel = hiltViewModel()
    var isGlobalAddRecordSheetVisible by remember { mutableStateOf(false) }

    val items = listOf(
        NavigationItem.Home,
        NavigationItem.Calendar,
        NavigationItem.Tracker,
        NavigationItem.Analysis,
        NavigationItem.Settings
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButton = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            if (currentRoute == NavigationItem.Home.route || currentRoute == NavigationItem.Calendar.route || currentRoute == NavigationItem.Tracker.route) {
                FloatingActionButton(
                    onClick = { isGlobalAddRecordSheetVisible = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("fab_add_record")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "快速记录")
                }
            }
        },
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = stringResource(item.titleResId)) },
                        label = { Text(stringResource(item.titleResId), fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        selected = selected,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.testTag("nav_item_${item.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = NavigationItem.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(
                    route = NavigationItem.Home.route,
                    deepLinks = listOf(navDeepLink { uriPattern = "womenhealth://home" })
                ) {
                    HomeScreen(
                        analysis = analysis,
                        currentMode = currentMode,
                        onUpdateMode = onUpdateMode
                    )
                }

                composable(
                    route = NavigationItem.Calendar.route,
                    deepLinks = listOf(navDeepLink { uriPattern = "womenhealth://calendar" })
                ) {
                    val calendarViewModel: CalendarViewModel = hiltViewModel()
                    val recordsRes by calendarViewModel.records.collectAsStateWithLifecycle()
                    val records = (recordsRes as? Resource.Success)?.data ?: emptyList()
                    var isAddRecordSheetVisible by remember { mutableStateOf(false) }
                    
                    CalendarScreen(
                        records = records,
                        analysis = analysis,
                        onDeleteRecord = { record -> calendarViewModel.deletePeriodRecord(record) },
                        onAddRecordClick = { isAddRecordSheetVisible = true }
                    )
                    
                    if (isAddRecordSheetVisible) {
                        top.mizhoubaobei.womenhealth.ui.components.AddRecordSheet(
                            onDismissRequest = { isAddRecordSheetVisible = false },
                            onSaveRecord = { startDateStr, endDateStr, flowVal, symps, mds, note ->
                                calendarViewModel.addPeriodRecord(startDateStr, endDateStr, flowVal, symps, mds, note)
                                isAddRecordSheetVisible = false
                            }
                        )
                    }
                }

                composable(
                    route = NavigationItem.Tracker.route,
                    deepLinks = listOf(navDeepLink { uriPattern = "womenhealth://tracker" })
                ) {
                    val trackerViewModel: TrackerViewModel = hiltViewModel()
                    val waterCups by trackerViewModel.waterCups.collectAsStateWithLifecycle()
                    val beverageType by trackerViewModel.beverageType.collectAsStateWithLifecycle()
                    val sleepQuality by trackerViewModel.sleepQuality.collectAsStateWithLifecycle()
                    val warmthLevel by trackerViewModel.warmthLevel.collectAsStateWithLifecycle()
                    val bbtWeightHistory by trackerViewModel.bbtWeightHistory.collectAsStateWithLifecycle()
                    val todayBbt by trackerViewModel.todayBbt.collectAsStateWithLifecycle()
                    val todayWeight by trackerViewModel.todayWeight.collectAsStateWithLifecycle()
                    val aiGreeting by trackerViewModel.aiGreeting.collectAsStateWithLifecycle()
                    
                    val calendarViewModel: CalendarViewModel = hiltViewModel()
                    val recordsRes by calendarViewModel.records.collectAsStateWithLifecycle()
                    val records = (recordsRes as? Resource.Success)?.data ?: emptyList()
                    TrackerScreen(
                        waterCups = waterCups,
                        beverageType = beverageType,
                        sleepQuality = sleepQuality,
                        warmthLevel = warmthLevel,
                        onUpdateWater = { c -> trackerViewModel.updateWaterCups(c) },
                        onUpdateBeverage = { b -> trackerViewModel.updateBeverageType(b) },
                        onUpdateSleep = { q -> trackerViewModel.updateSleepQuality(q) },
                        onUpdateWarmth = { w -> trackerViewModel.updateWarmthLevel(w) },
                        records = records,
                        analysis = analysis,
                        bbtWeightHistory = bbtWeightHistory,
                        todayBbt = todayBbt,
                        todayWeight = todayWeight,
                        onUpdateBbt = { b -> trackerViewModel.updateBbt(b) },
                        onUpdateWeight = { w -> trackerViewModel.updateWeight(w) },
                        aiGreeting = aiGreeting,
                        onTimeContextResolved = { timeCtx, holCtx, behCtx, lightCtx -> trackerViewModel.fetchAIGreeting(timeCtx, holCtx, behCtx, lightCtx) }
                    )
                }

                composable(
                    route = NavigationItem.Analysis.route,
                    deepLinks = listOf(navDeepLink { uriPattern = "womenhealth://analysis" })
                ) {
                    AnalysisScreen()
                }
                
                composable(
                    route = NavigationItem.Settings.route,
                    deepLinks = listOf(navDeepLink { uriPattern = "womenhealth://settings" })
                ) {
                    SettingsScreen()
                }
            }
        }
        if (isGlobalAddRecordSheetVisible) {
            top.mizhoubaobei.womenhealth.ui.components.AddRecordSheet(
                onDismissRequest = { isGlobalAddRecordSheetVisible = false },
                onSaveRecord = { startDateStr, endDateStr, flowVal, symps, mds, note ->
                    calendarViewModel.addPeriodRecord(startDateStr, endDateStr, flowVal, symps, mds, note)
                    isGlobalAddRecordSheetVisible = false
                }
            )
        }
    }
}

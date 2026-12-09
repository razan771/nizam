package com.nizam.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nizam.app.di.AppContainer
import com.nizam.app.notification.NizamDeepLinks
import com.nizam.app.ui.common.NizamViewModelFactory
import com.nizam.app.ui.dashboard.DashboardScreen
import com.nizam.app.ui.dashboard.DashboardViewModel
import com.nizam.app.ui.onboarding.OnboardingScreen
import com.nizam.app.ui.onboarding.OnboardingViewModel
import com.nizam.app.ui.onboarding.IntroScreen
import com.nizam.app.ui.settings.SettingsAndPermissionsScreen
import com.nizam.app.ui.settings.UsagePermissionGuideScreen
import com.nizam.app.ui.tools.cultural.ReadingScreen
import com.nizam.app.ui.tools.cultural.ReadingViewModel
import com.nizam.app.ui.tools.emotional.GratitudeScreen
import com.nizam.app.ui.tools.emotional.GratitudeViewModel
import com.nizam.app.ui.tools.financial.SavingsScreen
import com.nizam.app.ui.tools.financial.SavingsViewModel
import com.nizam.app.ui.tools.health.HealthScreen
import com.nizam.app.ui.tools.health.HealthViewModel
import com.nizam.app.ui.tools.personal.PersonalAndAlarmsScreen
import com.nizam.app.ui.tools.personal.PersonalViewModel
import com.nizam.app.ui.tools.psychological.HabitsScreen
import com.nizam.app.ui.tools.psychological.HabitsViewModel
import com.nizam.app.ui.tools.religious.AdhkarScreen
import com.nizam.app.ui.tools.religious.AdhkarViewModel
import com.nizam.app.ui.tools.social.SocialEventsScreen
import com.nizam.app.ui.tools.social.SocialViewModel

@Composable
fun NizamNavHost(
    container: AppContainer,
    pendingDeepLinkRoute: String?,
    onDeepLinkConsumed: () -> Unit
) {
    var startDestination by remember { mutableStateOf<String?>(null) }
    var profileNeedsOnboarding by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val profile = container.contextRepository.getProfile()
        profileNeedsOnboarding = !profile.onboardingCompleted
        startDestination = when {
            !container.introPreferences.hasSeenIntro() -> "intro?replay=false"
            profile.onboardingCompleted -> "dashboard"
            else -> "onboarding?edit=false"
        }
    }

    val start = startDestination
    if (start == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()

    LaunchedEffect(pendingDeepLinkRoute) {
        if (!pendingDeepLinkRoute.isNullOrBlank()) {
            navController.navigate(pendingDeepLinkRoute) {
                launchSingleTop = true
            }
            onDeepLinkConsumed()
        }
    }

    NavHost(
        navController = navController,
        startDestination = start
    ) {
        composable(
            route = "intro?replay={replay}",
            arguments = listOf(navArgument("replay") {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { entry ->
            val replay = entry.arguments?.getBoolean("replay") ?: false
            IntroScreen(
                onStarted = {
                    container.introPreferences.markIntroSeen()
                    if (replay) {
                        navController.popBackStack()
                    } else {
                        val next = if (profileNeedsOnboarding) "onboarding?edit=false" else "dashboard"
                        navController.navigate(next) {
                            popUpTo("intro?replay=false") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = "onboarding?edit={edit}",
            arguments = listOf(navArgument("edit") {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { backStackEntry ->
            val isEdit = backStackEntry.arguments?.getBoolean("edit") ?: false
            val vm: OnboardingViewModel = viewModel(
                factory = NizamViewModelFactory {
                    OnboardingViewModel(container.contextRepository, container.aspectsRepository)
                }
            )
            OnboardingScreen(
                viewModel = vm,
                isEditingExisting = isEdit,
                onCompleted = {
                    if (isEdit) {
                        navController.popBackStack()
                    } else {
                        navController.navigate("dashboard") {
                            popUpTo("onboarding?edit=false") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("dashboard") {
            val vm: DashboardViewModel = viewModel(
                factory = NizamViewModelFactory {
                    DashboardViewModel(
                        contextRepository = container.contextRepository,
                        aspectsRepository = container.aspectsRepository,
                        alarmRepository = container.alarmRepository,
                        usageRepository = container.usageRepository,
                        notificationManager = container.notificationManager
                    )
                }
            )
            DashboardScreen(
                viewModel = vm,
                onOpenAspect = { aspect ->
                    navController.navigate(NizamDeepLinks.routeForAspect(aspect))
                },
                onEditContext = {
                    navController.navigate("onboarding?edit=true")
                },
                onOpenSettings = {
                    navController.navigate("settings")
                },
                onOpenUsageGuide = {
                    navController.navigate("usage_guide")
                }
            )
        }

        composable("settings") {
            SettingsAndPermissionsScreen(
                onOpenUsageGuide = { navController.navigate("usage_guide") },
                onEditContext = { navController.navigate("onboarding?edit=true") },
                onReplayIntro = { navController.navigate("intro?replay=true") },
                onBack = { navController.popBackStack() }
            )
        }

        composable("usage_guide") {
            UsagePermissionGuideScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = "aspect/religious/adhkar?category={category}",
            arguments = listOf(navArgument("category") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category")
            val vm: AdhkarViewModel = viewModel(
                factory = NizamViewModelFactory { AdhkarViewModel(container.aspectsRepository) }
            )
            AdhkarScreen(
                viewModel = vm,
                initialCategoryQuery = category,
                onBack = { navController.popBackStack() }
            )
        }

        composable("aspect/financial/savings") {
            val vm: SavingsViewModel = viewModel(
                factory = NizamViewModelFactory { SavingsViewModel(container.aspectsRepository) }
            )
            SavingsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(
            route = "aspect/psychological/habits?source={source}",
            arguments = listOf(navArgument("source") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val source = backStackEntry.arguments?.getString("source")
            val vm: HabitsViewModel = viewModel(
                factory = NizamViewModelFactory { HabitsViewModel(container.aspectsRepository) }
            )
            HabitsScreen(
                viewModel = vm,
                openedFromSocialLimit = source == "social_limit",
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "aspect/health/tracker?alert={alert}",
            arguments = listOf(navArgument("alert") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val alert = backStackEntry.arguments?.getString("alert")
            val vm: HealthViewModel = viewModel(
                factory = NizamViewModelFactory { HealthViewModel(container.aspectsRepository) }
            )
            HealthScreen(
                viewModel = vm,
                alertType = alert,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "aspect/personal/alarms?alarmId={alarmId}",
            arguments = listOf(navArgument("alarmId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            val vm: PersonalViewModel = viewModel(
                factory = NizamViewModelFactory {
                    PersonalViewModel(
                        container.contextRepository,
                        container.alarmRepository,
                        container.aspectsRepository
                    )
                }
            )
            PersonalAndAlarmsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable("aspect/social/connections") {
            val vm: SocialViewModel = viewModel(
                factory = NizamViewModelFactory {
                    SocialViewModel(container.contextRepository, container.aspectsRepository)
                }
            )
            SocialEventsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable("aspect/emotional/gratitude") {
            val vm: GratitudeViewModel = viewModel(
                factory = NizamViewModelFactory { GratitudeViewModel(container.aspectsRepository) }
            )
            GratitudeScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable("aspect/cultural/reading") {
            val vm: ReadingViewModel = viewModel(
                factory = NizamViewModelFactory { ReadingViewModel(container.aspectsRepository) }
            )
            ReadingScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }
    }
}

package com.nizam.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nizam.app.core.model.GrammaticalGender
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.MaritalStatus
import com.nizam.app.core.util.ArabicTextFormatter
import com.nizam.app.core.util.DateTimeUtils
import kotlin.math.roundToInt

private const val PROFILE_PAGE = 0
private const val FAMILY_PAGE = 1
private const val FIRST_ASPECT_PAGE = 2
private val LAST_PAGE = FIRST_ASPECT_PAGE + LifeAspect.entries.size

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    isEditingExisting: Boolean,
    onCompleted: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile
    var page by remember { mutableIntStateOf(PROFILE_PAGE) }
    var busyLabel by remember { mutableStateOf("") }
    var busyStartHour by remember { mutableIntStateOf(9) }
    var busyEndHour by remember { mutableIntStateOf(14) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditingExisting) "تحديث بياناتك" else "تقييم دائرة التوازن"
                    )
                },
                navigationIcon = {
                    if (page > PROFILE_PAGE) {
                        IconButton(onClick = { page-- }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "السابق")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "التقييم مساحة للتأمل لا للحكم على الذات. تُحفظ بياناتك على جهازك.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "الصفحة ${page + 1} من ${LAST_PAGE + 1}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    slideInHorizontally(initialOffsetX = { -it }) togetherWith
                        slideOutHorizontally(targetOffsetX = { it })
                },
                label = "onboarding-page"
            ) { visiblePage ->
                when {
                    visiblePage == PROFILE_PAGE -> {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("الاسم وطريقة النداء", style = MaterialTheme.typography.titleMedium)
                                OutlinedTextField(
                                    value = profile.name,
                                    onValueChange = viewModel::updateName,
                                    label = { Text("الاسم") },
                                    placeholder = { Text("مثال: رزان") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = profile.salutation,
                                    onValueChange = viewModel::updateSalutation,
                                    label = { Text("طريقة النداء في المنبهات والرسائل") },
                                    placeholder = { Text("مثال: رزان أو أم محمد") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GrammaticalGender.entries.forEach { gender ->
                                        FilterChip(
                                            selected = profile.grammaticalGender == gender,
                                            onClick = { viewModel.updateGender(gender) },
                                            label = { Text(gender.labelAr) }
                                        )
                                    }
                                }
                                val sampleVoice = ArabicTextFormatter.buildVoiceAlarmMessage(
                                    userName = profile.name,
                                    salutation = profile.salutation,
                                    gender = profile.grammaticalGender,
                                    rawTaskText = "موعدك القادم"
                                )
                                Text(
                                    text = "معاينة النداء: \"$sampleVoice\"",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    visiblePage == FAMILY_PAGE -> {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("الحالة الاجتماعية والأسرية", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "تساعد هذه المعلومة على ملاءمة رسائل الصلة والاهتمام، ويمكن تغييرها لاحقاً.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MaritalStatus.entries.forEach { status ->
                                        FilterChip(
                                            selected = profile.maritalStatus == status,
                                            onClick = { viewModel.updateMaritalStatus(status) },
                                            label = { Text(status.labelAr) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    visiblePage < LAST_PAGE -> {
                        val aspect = LifeAspect.entries[visiblePage - FIRST_ASPECT_PAGE]
                        AspectAssessmentPage(
                            aspect = aspect,
                            score = state.aspectScores[aspect] ?: 5,
                            onScoreChanged = { viewModel.updateAspectScore(aspect, it) }
                        )
                    }

                    else -> {
                        SchedulePreferencesPage(
                            profile = profile,
                            busyLabel = busyLabel,
                            onBusyLabelChange = { busyLabel = it },
                            busyStartHour = busyStartHour,
                            onBusyStartHourChange = { busyStartHour = it },
                            busyEndHour = busyEndHour,
                            onBusyEndHourChange = { busyEndHour = it },
                            onSleepTimesChange = viewModel::updateSleepTimes,
                            onAddBusyWindow = {
                                viewModel.addBusyWindow(busyStartHour * 60, busyEndHour * 60, busyLabel)
                                busyLabel = ""
                            },
                            onRemoveBusyWindow = viewModel::removeBusyWindow
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (page > PROFILE_PAGE) {
                    OutlinedButton(
                        onClick = { page-- },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                        Text("السابق")
                    }
                }
                Button(
                    onClick = {
                        if (page < LAST_PAGE) {
                            page++
                        } else {
                            viewModel.saveAndContinue(onCompleted)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        when {
                            page < LAST_PAGE -> "التالي"
                            isEditingExisting -> "حفظ التعديلات"
                            else -> "ابدأ رحلة التوازن"
                        }
                    )
                    if (page < LAST_PAGE) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AspectAssessmentPage(
    aspect: LifeAspect,
    score: Int,
    onScoreChanged: (Int) -> Unit
) {
    val guidance = when (aspect) {
        LifeAspect.RELIGIOUS ->
            "تأمل في العبادات الظاهرة والقلبية كالإخلاص والتوكل والخشية، دون جلد للذات أو تزكية لها."
        LifeAspect.HEALTH ->
            "راعِ التزامك بعلاجك وتمارينك ومحاولتك اختيار وجبات صحية خلال اليوم."
        LifeAspect.PERSONAL ->
            "قيّم عنايتك بنظافة نفسك ومحيطك، حتى حين تكون وحدك."
        LifeAspect.SOCIAL ->
            "تأمل قدرتك على بناء العلاقات وإطالة أمدها وصيانتها بالاعتذار وقبوله."
        LifeAspect.FINANCIAL ->
            "انظر إلى موازنتك بين الدخل والمصاريف الشهرية وحفظ الفائض."
        LifeAspect.PSYCHOLOGICAL ->
            "قيّم اتزان مزاجك وهدوءك بعد الغضب ومرونتك دون حساسية مفرطة."
        LifeAspect.EMOTIONAL ->
            "تأمل صفاء مشاعرك ورحمتك وارتباطك الإيجابي بمن حولك وببيئتك."
        LifeAspect.CULTURAL ->
            "قيّم حرصك على القراءة المنهجية والدورات وتدوين الفوائد، لا الأخبار العابرة فقط."
    }
    val question = when (aspect) {
        LifeAspect.RELIGIOUS -> "مدى التزامك بالعبادات: صلاتك وقرآنك وصيامك وأذكارك؟"
        LifeAspect.HEALTH -> "مدى التزامك بعلاجك وتمارينك ومحاولتك ضبط وجبات صحية؟"
        LifeAspect.PERSONAL -> "مدى عنايتك بنظافة نفسك ومحيطك حتى بعيداً عن الناس؟"
        LifeAspect.SOCIAL -> "مدى قدرتك على بناء علاقة وصيانتها بالاعتذار وقبول الاعتذار؟"
        LifeAspect.FINANCIAL -> "مدى انضباطك في الموازنة بين دخلك ومصاريفك وحفظ الفائض؟"
        LifeAspect.PSYCHOLOGICAL -> "مدى اتزان مزاجك وسرعة هدوئك بعد الغضب ومرونتك؟"
        LifeAspect.EMOTIONAL -> "مدى صفاء مشاعرك ورحمتك وارتباطك الإيجابي بمن حولك؟"
        LifeAspect.CULTURAL -> "مدى حرصك على القراءة المنهجية والدورات المفيدة وتدوين الفوائد؟"
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("الجانب ${aspect.titleAr}", style = MaterialTheme.typography.titleLarge)
            Text(
                "قيّم نفسك من 1 إلى 10 (1 أقل ما يمكن، 10 أكثر ما يمكن): $question",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(guidance, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1 • أقل ما يمكن")
                Text("$score / 10", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                Text("10 • أكثر ما يمكن")
            }
            Slider(
                value = score.toFloat(),
                onValueChange = { onScoreChanged(it.roundToInt().coerceIn(1, 10)) },
                valueRange = 1f..10f,
                steps = 8
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SchedulePreferencesPage(
    profile: com.nizam.app.data.local.entity.UserProfileEntity,
    busyLabel: String,
    onBusyLabelChange: (String) -> Unit,
    busyStartHour: Int,
    onBusyStartHourChange: (Int) -> Unit,
    busyEndHour: Int,
    onBusyEndHourChange: (Int) -> Unit,
    onSleepTimesChange: (Int, Int) -> Unit,
    onAddBusyWindow: () -> Unit,
    onRemoveBusyWindow: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("أوقات النوم والانشغال", style = MaterialTheme.typography.titleMedium)
            val sleepStartHour = profile.sleepStartMinute / 60
            val sleepEndHour = profile.sleepEndMinute / 60
            Text("بداية النوم: ${DateTimeUtils.formatMinuteOfDay(profile.sleepStartMinute)}")
            Slider(
                value = sleepStartHour.toFloat(),
                onValueChange = { hour ->
                    onSleepTimesChange(hour.roundToInt() * 60, profile.sleepEndMinute)
                },
                valueRange = 20f..23f,
                steps = 2
            )
            Text("الاستيقاظ: ${DateTimeUtils.formatMinuteOfDay(profile.sleepEndMinute)}")
            Slider(
                value = sleepEndHour.toFloat(),
                onValueChange = { hour ->
                    onSleepTimesChange(profile.sleepStartMinute, hour.roundToInt() * 60)
                },
                valueRange = 4f..10f,
                steps = 5
            )
            Text("أوقات الانشغال اليومي (تُحترم فيها الإشعارات)", style = MaterialTheme.typography.bodyLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = busyLabel,
                    onValueChange = onBusyLabelChange,
                    label = { Text("سبب الانشغال") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = onAddBusyWindow) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("إضافة")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("من: ${DateTimeUtils.formatMinuteOfDay(busyStartHour * 60)}")
                Text("إلى: ${DateTimeUtils.formatMinuteOfDay(busyEndHour * 60)}")
            }
            Slider(
                value = busyStartHour.toFloat(),
                onValueChange = { onBusyStartHourChange(it.roundToInt()) },
                valueRange = 6f..20f
            )
            Slider(
                value = busyEndHour.toFloat(),
                onValueChange = { onBusyEndHourChange(it.roundToInt().coerceAtLeast(busyStartHour + 1)) },
                valueRange = 7f..22f
            )
            profile.busyWindows.forEachIndexed { index, window ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${window.label}: ${DateTimeUtils.formatMinuteOfDay(window.startMinuteOfDay)} - ${DateTimeUtils.formatMinuteOfDay(window.endMinuteOfDay)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    IconButton(onClick = { onRemoveBusyWindow(index) }) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف")
                    }
                }
            }
        }
    }
}

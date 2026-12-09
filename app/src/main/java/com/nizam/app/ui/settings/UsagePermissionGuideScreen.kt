package com.nizam.app.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nizam.app.NizamApplication

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsagePermissionGuideScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val usageRepository = (context.applicationContext as NizamApplication).container.usageRepository
    var granted by remember { mutableStateOf(usageRepository.hasUsagePermission()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إذن إحصاءات الاستخدام") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "لماذا نطلب إذن الوصول إلى بيانات الاستخدام؟",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "• لحساب مدة استخدام تطبيقات التواصل الاجتماعي المحددة فقط خلال اليوم.\n" +
                            "• لرصد السهر أمام الشاشات قبل موعد نومك وإرسال تنبيه رفيق يفتح أذكار النوم أو عدّاد العادات.\n" +
                            "• خصوصيتك محفوظة 100%: جميع الحسابات تتم محلياً على جهازك ولا يغادر أي سجل هاتفك.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = if (granted) "الحالة الحالية: الإذن مفعّل" else "الحالة الحالية: غير مفعّل بعد",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Button(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("فتح إعدادات الوصول للاستخدام")
            }

            OutlinedButton(
                onClick = { granted = usageRepository.hasUsagePermission() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تحقق من تفعيل الإذن الآن")
            }
        }
    }
}

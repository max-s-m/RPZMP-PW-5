package com.example.pw5.composables

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

data class SubstationSettings(
    val operatorName: String = "Диспетчер ТП-17",
    val targetVoltageKv: String = "110"
)

@Composable
fun NavLevel3() {
    val navController = rememberNavController()
    var settings by remember { mutableStateOf(SubstationSettings()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        NavHost(
            navController = navController,
            startDestination = "main_menu",
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            composable("main_menu") {
                SubstationMainMenu(
                    settings = settings,
                    onOpenMonitoring = {
                        navController.navigate("monitoring/${Uri.encode(settings.targetVoltageKv)}")
                    },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }
            composable(
                route = "monitoring/{voltage}",
                arguments = listOf(navArgument("voltage") { type = NavType.StringType })
            ) { entry ->
                val voltage = entry.arguments?.getString("voltage") ?: "110"
                SubstationTelemetryScreen(
                    targetVoltage = voltage,
                    operatorName = settings.operatorName,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("settings") {
                SubstationSettingsScreen(
                    currentSettings = settings,
                    onSave = { updated ->
                        settings = updated
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }
    }
}


@Composable
private fun SubstationMainMenu(
    settings: SubstationSettings,
    onOpenMonitoring: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Автоматизована підстанція №17",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        SubstationInfoBlock(
            label = "Активний оператор",
            value = settings.operatorName
        )
        SubstationInfoBlock(
            label = "Уставка напруги",
            value = "${settings.targetVoltageKv} кВ"
        )
        Spacer(modifier = Modifier.height(8.dp))
        MenuActionButton(text = "Телеметрія підстанції", onClick = onOpenMonitoring)
        MenuActionButton(text = "Налаштування автоматики", onClick = onOpenSettings)
    }
}


@Composable
private fun SubstationTelemetryScreen(
    targetVoltage: String,
    operatorName: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Телеметрія підстанції", style = MaterialTheme.typography.titleLarge)
        SubstationInfoBlock(label = "Відповідальний", value = operatorName)
        SubstationInfoBlock(label = "Задана уставка", value = "$targetVoltage кВ")
        SubstationInfoBlock(label = "Стан РПН", value = "Автоматичний режим")
        Spacer(modifier = Modifier.height(8.dp))
        MenuActionButton(text = "Повернутися в меню", onClick = onBack)
    }
}


@Composable
private fun SubstationSettingsScreen(
    currentSettings: SubstationSettings,
    onSave: (SubstationSettings) -> Unit,
    onCancel: () -> Unit
) {
    var operator by remember { mutableStateOf(currentSettings.operatorName) }
    var voltage by remember { mutableStateOf(currentSettings.targetVoltageKv) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Налаштування підстанції", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = operator,
            onValueChange = { operator = it },
            label = { Text("ПІБ / Код оператора") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = voltage,
            onValueChange = { voltage = it },
            label = { Text("Уставка напруги (кВ)") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    onSave(
                        SubstationSettings(
                            operatorName = operator.ifBlank { currentSettings.operatorName },
                            targetVoltageKv = voltage.ifBlank { currentSettings.targetVoltageKv }
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            ) { Text("Зберегти") }

            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) { Text("Назад") }
        }
    }
}


@Composable
private fun MenuActionButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text = text)
    }
}


@Composable
private fun SubstationInfoBlock(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(text = value, style = MaterialTheme.typography.titleSmall)
        }
    }
}
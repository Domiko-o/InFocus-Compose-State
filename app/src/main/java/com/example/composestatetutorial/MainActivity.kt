package com.example.composestatetutorial

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.composestatetutorial.ui.theme.ComposeStateTutorialTheme

private const val TAG = "ComposeLessons"

/** Урок 9: объект создаётся один раз, но пересоздаётся при смене key. */
class EvenOdd(private val uppercase: Boolean) {
    fun check(value: Int): String {
        var result = if (value % 2 == 0) "чётное" else "нечётное"
        if (uppercase) result = result.uppercase()
        return result
    }

    override fun toString(): String =
        "EvenOdd(uppercase=$uppercase, hash=${hashCode().toHexString()})"
}

/** Урок 6 и 8: счётчик получает значение и сообщает о клике через колбэк. */
@Composable
fun ClickCounter(counterValue: Int, onCounterClick: () -> Unit) {
    Log.d(TAG, "ClickCounter $counterValue")
    Text(
        text = "Урок 6–8 · Кликов: $counterValue (нажмите, чтобы увеличить)",
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCounterClick)
            .padding(12.dp),
        style = MaterialTheme.typography.bodyLarge
    )
}

/** Урок 8: функция перезапускается только когда меняется её входной текст. */
@Composable
fun InfoText(text: String) {
    Log.d(TAG, "InfoText $text")
    Text(text = text, style = MaterialTheme.typography.titleMedium)
}

/** Урок 7: чекбокс не хранит состояние сам — состояние приходит снаружи. */
@Composable
fun CheckboxWithLabel(
    checked: Boolean,
    label: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Один экран со всеми изученными элементами уроков 6–10. */
@Composable
fun HomeScreen(
    counter: State<Int>,
    onCounterClick: () -> Unit,
    details: State<Boolean>,
    onDetailsChange: (Boolean) -> Unit,
    name: State<String>,
    onNameChange: (String) -> Unit,
    uppercase: State<Boolean>,
    onUppercaseChange: (Boolean) -> Unit
) {
    Log.d(TAG, "HomeScreen")

    // Чтение State подписывает функцию на изменения (урок 6).
    val counterValue by counter
    val detailsValue by details
    val nameValue by name
    val uppercaseValue by uppercase

    // Урок 9: remember с key — объект пересоздаётся при смене uppercase.
    val evenOdd = remember(uppercaseValue) { EvenOdd(uppercaseValue) }

    // Урок 10: локальный State внутри Composable и делегат by.
    var showTip by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("InFocus · уроки 6–10", style = MaterialTheme.typography.headlineMedium)

        ClickCounter(counterValue = counterValue, onCounterClick = onCounterClick)
        InfoText(text = if (counterValue < 3) "Ещё кликайте" else "Достаточно кликов")

        Text(
            text = "Урок 9 · Четность: $counterValue — ${evenOdd.check(counterValue)}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(text = evenOdd.toString(), style = MaterialTheme.typography.bodySmall)

        CheckboxWithLabel(
            checked = detailsValue,
            label = "Урок 7 · Показать подробности",
            onCheckedChange = onDetailsChange
        )
        if (detailsValue) {
            Text("State хранится в Activity, а Composable получает его и колбэк.")
        }

        OutlinedTextField(
            value = nameValue,
            onValueChange = onNameChange,
            label = { Text("Урок 7 · Введите имя") },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Привет, $nameValue!", style = MaterialTheme.typography.titleMedium)

        CheckboxWithLabel(
            checked = uppercaseValue,
            label = "Урок 9 · Верхний регистр (ключ remember)",
            onCheckedChange = onUppercaseChange
        )

        CheckboxWithLabel(
            checked = showTip,
            label = "Урок 10 · remember + mutableStateOf",
            onCheckedChange = { showTip = it }
        )
        if (showTip) {
            Text("Локальный State не сбрасывается при рекомпозиции экрана.")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // State hoisting (урок 6): состояние живёт снаружи Composable.
        val counter = mutableStateOf(0)
        val details = mutableStateOf(false)
        val name = mutableStateOf("Диана")
        val uppercase = mutableStateOf(false)

        setContent {
            ComposeStateTutorialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        counter = counter,
                        onCounterClick = { counter.value++ },
                        details = details,
                        onDetailsChange = { details.value = it },
                        name = name,
                        onNameChange = { name.value = it },
                        uppercase = uppercase,
                        onUppercaseChange = { uppercase.value = it }
                    )
                }
            }
        }
    }
}

@Preview(name = "Light theme", showBackground = true)
@Preview(
    name = "Dark theme",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun HomeScreenPreview() {
    ComposeStateTutorialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            HomeScreen(
                counter = remember { mutableStateOf(4) },
                onCounterClick = {},
                details = remember { mutableStateOf(true) },
                onDetailsChange = {},
                name = remember { mutableStateOf("Диана") },
                onNameChange = {},
                uppercase = remember { mutableStateOf(false) },
                onUppercaseChange = {}
            )
        }
    }
}

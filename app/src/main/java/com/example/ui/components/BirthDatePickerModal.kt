package com.example.ui.components

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.data.model.CelestialCalendar
import com.example.ui.theme.AlabasterStarlight
import com.example.ui.theme.ChampagnePearl
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MoonlitSilver
import com.example.ui.theme.SmokedIndigo
import com.example.ui.theme.TwilightMidnight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthDatePickerModal(
    initialIsoDate: String,
    onDismiss: () -> Unit,
    onConfirmIsoDate: (String) -> Unit
) {
    val currentYear = remember { Calendar.getInstance(TimeZone.getTimeZone("UTC")).get(Calendar.YEAR) }
    val todayEndMs = remember { System.currentTimeMillis() }

    val initialMillis = remember(initialIsoDate) {
        if (initialIsoDate.isBlank()) {
            // Default to Jan 1, 1995 UTC for easier scrolling
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(1995, Calendar.JANUARY, 1, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        } else {
            runCatching {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(initialIsoDate)?.time
            }.getOrNull() ?: todayEndMs
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        yearRange = 1900..currentYear,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= todayEndMs
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year in 1900..currentYear
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        onConfirmIsoDate(CelestialCalendar.epochUtcToIsoBirthDate(millis))
                    }
                    onDismiss()
                },
                enabled = datePickerState.selectedDateMillis != null
            ) {
                Text("Save", color = ChampagnePearl)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MoonlitSilver)
            }
        },
        colors = DatePickerDefaults.colors(containerColor = SmokedIndigo)
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    text = "Select your birthdate",
                    color = AlabasterStarlight
                )
            },
            colors = DatePickerDefaults.colors(
                containerColor = SmokedIndigo,
                titleContentColor = AlabasterStarlight,
                headlineContentColor = ChampagnePearl,
                weekdayContentColor = MoonlitSilver,
                subheadContentColor = MoonlitSilver,
                yearContentColor = MoonlitSilver,
                currentYearContentColor = ChampagnePearl,
                selectedYearContentColor = TwilightMidnight,
                selectedYearContainerColor = ChampagnePearl,
                dayContentColor = AlabasterStarlight,
                selectedDayContentColor = TwilightMidnight,
                selectedDayContainerColor = MoonlitSilver,
                todayContentColor = ChampagnePearl,
                todayDateBorderColor = ChampagnePearl,
                navigationContentColor = MoonlitSilver,
                dividerColor = MidnightSlate
            )
        )
    }
}

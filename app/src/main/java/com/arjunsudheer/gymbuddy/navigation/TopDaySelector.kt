package com.arjunsudheer.gymbuddy.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class WeekDayOption(
    val key: String,
    val fullName: String,
    val dateLabel: String
)

private val shortToCalendarDay = mapOf(
    "Sun" to Calendar.SUNDAY,
    "Mon" to Calendar.MONDAY,
    "Tue" to Calendar.TUESDAY,
    "Wed" to Calendar.WEDNESDAY,
    "Thu" to Calendar.THURSDAY,
    "Fri" to Calendar.FRIDAY,
    "Sat" to Calendar.SATURDAY
)

private val shortToFullDay = mapOf(
    "Sun" to "Sunday",
    "Mon" to "Monday",
    "Tue" to "Tuesday",
    "Wed" to "Wednesday",
    "Thu" to "Thursday",
    "Fri" to "Friday",
    "Sat" to "Saturday"
)

/**
 * Pairs each short weekday key in [days] with its full name and formatted calendar date for the
 * current Sunday-to-Saturday week.
 */
private fun buildCurrentWeekOptions(days: List<String>): List<WeekDayOption> {
    val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    val today = Calendar.getInstance()
    // Anchor on Sunday of the current week so each weekday key resolves to this week's date.
    val sundayOffset = today.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    val weekStart = (today.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, -sundayOffset)
    }

    return days.map { day ->
        val fullName = shortToFullDay[day] ?: day
        val calendarDay = shortToCalendarDay[day]
        val dateLabel = if (calendarDay != null) {
            val offsetFromSunday = calendarDay - Calendar.SUNDAY
            val date = (weekStart.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, offsetFromSunday)
            }
            dateFormat.format(date.time)
        } else {
            ""
        }
        WeekDayOption(key = day, fullName = fullName, dateLabel = dateLabel)
    }
}

/**
 * Header dropdown displaying the active weekday and its date in the current calendar week.
 *
 * @param days Short weekday keys (e.g., `"Sun"`–`"Sat"`) to display in order.
 * @param selectedDay Currently active short weekday key.
 * @param onDaySelected Callback invoked with the chosen short weekday key.
 */
@Composable
fun TopDaySelector(
    days: List<String>,
    selectedDay: String,
    onDaySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    // Cached per `days` list; dates will not automatically roll over if the app stays open past midnight.
    val options = remember(days) { buildCurrentWeekOptions(days) }
    val selectedOption = options.firstOrNull { it.key == selectedDay } ?: options.firstOrNull()

    // BoxWithConstraints captures the full padded width so the DropdownMenu spans the header
    // instead of shrinking to the anchor chip's width.
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val menuWidth = maxWidth

        if (selectedOption != null) {
            Surface(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 172.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            // Symmetric padding reserves space for the trailing 20dp arrow icon
                            // so the day label remains visually centered.
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = selectedOption.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selectedOption.dateLabel.isNotEmpty()) {
                            Text(
                                text = selectedOption.dateLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "Collapse day picker" else "Expand day picker",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(20.dp)
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.width(menuWidth)
        ) {
            options.forEach { option ->
                val isSelected = option.key == selectedDay
                DropdownMenuItem(
                    modifier = Modifier.background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else Color.Transparent
                    ),
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.fullName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = option.dateLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        onDaySelected(option.key)
                        expanded = false
                    }
                )
            }
        }
    }
}

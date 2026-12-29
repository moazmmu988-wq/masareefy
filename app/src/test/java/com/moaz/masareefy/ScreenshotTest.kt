package com.moaz.masareefy

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.moaz.masareefy.ui.AppColors
import com.moaz.masareefy.ui.HomeScreen
import com.moaz.masareefy.ui.MasareefyTheme
import com.moaz.masareefy.ui.MonthScreen
import com.moaz.masareefy.ui.monthSummary
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.YearMonth

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w420dp-h891dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val today = LocalDate.of(2026, 12, 30)

    private val sample = listOf(
        Expense(1, 4500, Category.FOOD, "فطار ومشروب", today.toEpochDay()),
        Expense(2, 2500, Category.TRANSPORT, "مشروع للشغل", today.toEpochDay()),
        Expense(3, 12000, Category.FOOD, "عشا بره", today.minusDays(1).toEpochDay()),
        Expense(4, 5000, Category.TOPUP, "شحن الخط", today.minusDays(2).toEpochDay()),
        Expense(5, 30000, Category.CLOTHES, "جزمة جديدة", today.minusDays(3).toEpochDay()),
        Expense(6, 8000, Category.OUTINGS, "سينما مع الصحاب", today.minusDays(4).toEpochDay())
    )

    private fun shot(name: String, content: @Composable () -> Unit) {
        compose.setContent {
            MasareefyTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(color = AppColors.Background, modifier = Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxSize()) { content() }
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun home() = shot("home") {
        HomeScreen(items = sample, today = today, onAdd = {}, onEdit = {})
    }

    @Test
    fun homeEmpty() = shot("home_empty") {
        HomeScreen(items = emptyList(), today = today, onAdd = {}, onEdit = {})
    }

    @Test
    fun month() = shot("month") {
        MonthScreen(
            summary = sample.monthSummary(YearMonth.of(2026, 12)),
            onPrev = {},
            onNext = {},
            canGoNext = false
        )
    }
}

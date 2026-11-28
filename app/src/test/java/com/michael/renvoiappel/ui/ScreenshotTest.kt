package com.michael.renvoiappel.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.michael.renvoiappel.data.ForwardingState
import com.michael.renvoiappel.domain.ForwardingType
import com.michael.renvoiappel.domain.Schedule
import java.time.DayOfWeek
import java.time.LocalTime
import com.michael.renvoiappel.ui.theme.RenvoiTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ScreenshotTest {

    @get:Rule val compose = createComposeRule()

    private val sample = ForwardingState(
        activeNumbers = mapOf(ForwardingType.UNCONDITIONAL to "+33612345678"),
        noReplyDelay = 20,
        recentNumbers = listOf("0123456789", "+33612345678"),
    )

    private fun shoot(name: String, content: @Composable () -> Unit) {
        compose.setContent { RenvoiTheme { Surface(Modifier.fillMaxSize()) { content() } } }
        compose.onRoot().captureRoboImage("screenshots/$name.png")
    }

    @Test fun accueil() = shoot("1_accueil") {
        HomeScreen(sample, 1, {}, {}, {}, {}, {})
    }

    @Test fun activerSansReponse() = shoot("2_activer_sans_reponse") {
        ActivateScreen(ForwardingType.NO_REPLY, "06 12 34 56 78", 20, sample.recentNumbers, {}, { _, _ -> })
    }

    private val evenings = Schedule(
        id = 1, type = ForwardingType.UNCONDITIONAL, number = "+33612345678",
        start = LocalTime.of(18, 0), end = LocalTime.of(8, 0),
        days = DayOfWeek.entries.take(5).toSet(),
    )

    @Test fun plages() = shoot("4_plages") {
        SchedulesScreen(
            listOf(
                evenings,
                evenings.copy(id = 2, type = ForwardingType.NO_REPLY, number = "0123456789",
                    start = LocalTime.of(12, 0), end = LocalTime.of(14, 0),
                    days = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY), enabled = false),
            ),
            exactAlarmsAllowed = true, {}, {}, {}, { _, _ -> }, {},
        )
    }

    @Test fun editeurPlage() = shoot("5_editeur_plage") {
        ScheduleEditor(evenings, "", {}, {}, {})
    }

    @Test fun permission() {
        compose.setContent {
            RenvoiTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box { HomeScreen(sample, 1, {}, {}, {}, {}, {}) }
                    PermissionDialog({}, {}, {})
                }
            }
        }
        captureScreenRoboImage("screenshots/3_permission.png")
    }
}

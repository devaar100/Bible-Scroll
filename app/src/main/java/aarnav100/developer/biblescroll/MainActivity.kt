package aarnav100.developer.biblescroll

import aarnav100.developer.biblescroll.data.rating.RatingAsks
import aarnav100.developer.biblescroll.data.rating.RatingMoment
import aarnav100.developer.biblescroll.data.reminder.ReminderNotifier
import aarnav100.developer.biblescroll.feature.rating.showPlayRatingOnRequest
import aarnav100.developer.biblescroll.feature.widgetask.ReminderWidgetAsk
import aarnav100.developer.biblescroll.data.settings.AppLanguage
import aarnav100.developer.biblescroll.feature.onboarding.OnboardingScreen
import aarnav100.developer.biblescroll.ui.BibleScrollAppUi
import aarnav100.developer.biblescroll.ui.DataErrorScreen
import aarnav100.developer.biblescroll.ui.navigation.PendingPlanLink
import aarnav100.developer.biblescroll.ui.navigation.PendingStudyLink
import aarnav100.developer.biblescroll.ui.navigation.StudyLinks
import aarnav100.developer.biblescroll.ui.navigation.PendingVerseLink
import aarnav100.developer.biblescroll.ui.navigation.PlanLinks
import aarnav100.developer.biblescroll.ui.navigation.VerseLinks
import aarnav100.developer.biblescroll.ui.theme.BibleScrollTheme
import aarnav100.developer.biblescroll.ui.theme.isDark
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var pendingVerseLink: PendingVerseLink

    @Inject
    lateinit var pendingPlanLink: PendingPlanLink

    @Inject
    lateinit var pendingStudyLink: PendingStudyLink

    @Inject
    lateinit var reminderWidgetAsk: ReminderWidgetAsk

    @Inject
    lateinit var ratingAsks: RatingAsks

    private val viewModel: MainViewModel by viewModels()

    /** Below Android 13, inflate in the language chosen in S2 (on 13+ the system does this). */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Hold the splash until settings load, so the first frame uses the saved theme (no flash).
        splash.setKeepOnScreenCondition {
            viewModel.settings.value == null || viewModel.onboardingComplete.value == null || viewModel.userData.value == null
        }
        enableEdgeToEdge()
        // Only on a fresh launch: after rotation the intent is the same one we already handled.
        if (savedInstanceState == null) handleVerseLink(intent)
        addOnNewIntentListener(::handleVerseLink)

        // Play rating asks (data/rating/RatingAsks.kt): the sheet for each allowed moment, and the 3rd, 5th, 7th…
        // fresh launch (not a rotation or a return from recent apps), once onboarding is done.
        showPlayRatingOnRequest(ratingAsks)
        if (savedInstanceState == null) lifecycleScope.launch {
            val launches = ratingAsks.recordLaunch()
            if (RatingAsks.isLaunchAsk(launches) && viewModel.onboardingComplete.filterNotNull().first()) {
                ratingAsks.onMoment(RatingMoment.LAUNCH)
            }
        }

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val onboarded by viewModel.onboardingComplete.collectAsStateWithLifecycle()
            val current = settings ?: return@setContent // splash still showing
            val complete = onboarded ?: return@setContent
            val userData by viewModel.userData.collectAsStateWithLifecycle()
            val dataStatus = userData ?: return@setContent
            val appDark = current.themeMode.isDark()
            // Onboarding finished in this session: the first rating ask, as the user lands on Home.
            var sawOnboarding by rememberSaveable { mutableStateOf(false) }
            if (!complete) sawOnboarding = true
            LaunchedEffect(complete, sawOnboarding) {
                if (complete && sawOnboarding) {
                    ratingAsks.onMoment(RatingMoment.ONBOARDING)
                    sawOnboarding = false
                }
            }
            BibleScrollTheme(current) {
                if (!dataStatus.ok) {
                    // user.db won't open. Never start empty over it: explain, offer a copy, let them retry.
                    LaunchedEffect(appDark) {
                        enableEdgeToEdge(statusBarStyle = barStyle(appDark), navigationBarStyle = barStyle(appDark))
                    }
                    DataErrorScreen(
                        checking = dataStatus.checking,
                        onRetry = viewModel::retryUserData,
                        onSaveCopy = viewModel::saveRawCopy,
                        savedResults = viewModel.rawCopySaved,
                    )
                } else if (!complete) {
                    // O2-O8 sit on app chrome, so both bars follow the app's light/dark mode.
                    LaunchedEffect(appDark) {
                        enableEdgeToEdge(statusBarStyle = barStyle(appDark), navigationBarStyle = barStyle(appDark))
                    }
                    OnboardingScreen()
                } else BibleScrollAppUi(
                    pendingVerse = pendingVerseLink,
                    pendingPlan = pendingPlanLink,
                    pendingStudy = pendingStudyLink,
                    appDark = appDark,
                    onSystemBarsDark = { statusDark, navigationDark ->
                        // Both bars follow what's under them: the feed's reading background on the
                        // Bible tab, the app theme everywhere else.
                        enableEdgeToEdge(
                            statusBarStyle = barStyle(statusDark),
                            navigationBarStyle = barStyle(navigationDark),
                        )
                    },
                )
            }
        }
    }

    private fun barStyle(dark: Boolean) =
        if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)

    /**
     * Widget taps arrive as biblescroll://verse/... links (Study as biblescroll://study/...), plan reminders as
     * biblescroll://plan/...; anything else is ignored.
     */
    private fun handleVerseLink(intent: Intent?) {
        VerseLinks.parse(intent?.dataString)?.let { ref ->
            pendingVerseLink.post(ref, fromApp = false)
            // The daily reminder opened the app: counted on the phone for the widget asks.
            if (intent?.getBooleanExtra(ReminderNotifier.EXTRA_FROM_REMINDER, false) == true) reminderWidgetAsk.onOpenedFromReminder(ref)
        }
        PlanLinks.parse(intent?.dataString)?.let(pendingPlanLink::post)
        // Still INITIALIZED only when called from onCreate: the link launched the app, so Back from the study exits.
        StudyLinks.parse(intent?.dataString)?.let {
            pendingStudyLink.post(it, startedApp = lifecycle.currentState == Lifecycle.State.INITIALIZED)
        }
    }
}

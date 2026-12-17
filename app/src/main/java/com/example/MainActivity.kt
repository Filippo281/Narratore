package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.configureAppCheck
import com.example.ui.screens.BonusMatchScreen
import com.example.ui.screens.ClassroomChallengeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.Section1LearnScreen
import com.example.ui.screens.Section2BoothScreen
import com.example.ui.screens.Section3DetectiveScreen
import com.example.ui.screens.Section4PovLabScreen
import com.example.ui.screens.Section5WritersScreen
import com.example.ui.screens.Section6FinalExamScreen
import com.example.ui.theme.ChiRaccontaTheme
import com.example.viewmodel.LabViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private const val ROUTE_HOME = "home"
private const val ROUTE_SECTION_1 = "section_1_learn"
private const val ROUTE_SECTION_2 = "section_2_booth"
private const val ROUTE_SECTION_3 = "section_3_detective"
private const val ROUTE_SECTION_4 = "section_4_pov"
private const val ROUTE_SECTION_5 = "section_5_writers"
private const val ROUTE_SECTION_6 = "section_6_final_exam"
private const val ROUTE_BONUS_MATCH = "bonus_five_narrators"
private const val ROUTE_CLASSROOM_CHALLENGE = "classroom_challenge"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            ChiRaccontaTheme {
                ChiRaccontaApp()
            }
        }
    }
}

@Composable
fun ChiRaccontaApp() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = { /* Solo & local LIM sections work offline without login */ },
            scope = scope
        )
    }

    val labViewModel: LabViewModel = viewModel(
        factory = LabViewModel.Factory(context)
    )
    val progress by labViewModel.progress.collectAsStateWithLifecycle()
    val savedTexts by labViewModel.savedTexts.collectAsStateWithLifecycle()
    val povEval by labViewModel.povEvaluation.collectAsStateWithLifecycle()
    val creativeEval by labViewModel.creativeEvaluation.collectAsStateWithLifecycle()
    val statusBanner by labViewModel.statusBanner.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                progress = progress,
                statusBanner = statusBanner,
                onDismissBanner = labViewModel::dismissBanner,
                onOpenSection1 = { navController.navigate(ROUTE_SECTION_1) },
                onOpenSection2 = { navController.navigate(ROUTE_SECTION_2) },
                onOpenSection3 = { navController.navigate(ROUTE_SECTION_3) },
                onOpenSection4 = { navController.navigate(ROUTE_SECTION_4) },
                onOpenSection5 = { navController.navigate(ROUTE_SECTION_5) },
                onOpenSection6 = { navController.navigate(ROUTE_SECTION_6) },
                onOpenBonusMatch = { navController.navigate(ROUTE_BONUS_MATCH) },
                onOpenClassroomChallenge = { navController.navigate(ROUTE_CLASSROOM_CHALLENGE) },
                onResetJourney = labViewModel::resetEntireJourney
            )
        }
        composable(ROUTE_SECTION_1) {
            Section1LearnScreen(
                progress = progress,
                onMarkLearned = labViewModel::markNarratorLearned,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUTE_SECTION_2) {
            Section2BoothScreen(
                progress = progress,
                onVisitVersion = labViewModel::markBoothVisited,
                onCompareAll = labViewModel::markBoothCompared,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUTE_SECTION_3) {
            Section3DetectiveScreen(
                progress = progress,
                onRecordAnswer = labViewModel::recordDetectiveAnswer,
                onResetCases = labViewModel::resetDetectiveProgress,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUTE_SECTION_4) {
            Section4PovLabScreen(
                progress = progress,
                savedTexts = savedTexts,
                evaluationState = povEval,
                onSaveDraft = { key, text -> labViewModel.saveStudentText(key, text) },
                onVerifyAi = labViewModel::evaluatePovTextWithAi,
                onVerifyOffline = labViewModel::evaluatePovTextOffline,
                onClearEvaluation = labViewModel::clearPovEvaluation,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUTE_SECTION_5) {
            Section5WritersScreen(
                progress = progress,
                savedTexts = savedTexts,
                evaluationState = creativeEval,
                onSaveStory = labViewModel::saveStudentText,
                onMarkCompleted = labViewModel::markCreativeCompleted,
                onVerifyAi = labViewModel::evaluateCreativeTextWithAi,
                onVerifyOffline = labViewModel::evaluateCreativeTextOffline,
                onClearEvaluation = labViewModel::clearCreativeEvaluation,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUTE_SECTION_6) {
            Section6FinalExamScreen(
                progress = progress,
                onCompleteExam = labViewModel::recordFinalExamResult,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUTE_BONUS_MATCH) {
            BonusMatchScreen(
                progress = progress,
                onScenarioSolved = labViewModel::markBonusScenarioCompleted,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ROUTE_CLASSROOM_CHALLENGE) {
            ClassroomChallengeScreen(
                progress = progress,
                currentUser = currentUser,
                onRecordChallengePlayed = labViewModel::recordLimChallengePlayed,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

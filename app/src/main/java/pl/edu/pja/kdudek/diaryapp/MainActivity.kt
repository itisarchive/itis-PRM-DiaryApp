package pl.edu.pja.kdudek.diaryapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.view.DiaryAddScreen
import pl.edu.pja.kdudek.diaryapp.ui.view.DiaryEditScreen
import pl.edu.pja.kdudek.diaryapp.ui.view.DiaryListScreen
import pl.edu.pja.kdudek.diaryapp.ui.view.DiaryMapScreen
import pl.edu.pja.kdudek.diaryapp.ui.view.PinLockScreen
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryAddViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryEditViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryListViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryMapViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.PinViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val pinViewModel: PinViewModel by viewModels()
    private val listViewModel: DiaryListViewModel by viewModels()
    private val addViewModel: DiaryAddViewModel by viewModels()
    private val editViewModel: DiaryEditViewModel by viewModels()
    private val mapViewModel: DiaryMapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiaryAppTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                Scaffold(
                    floatingActionButton = {
                        if (currentRoute == "/entries") {
                            SmallFloatingActionButton(
                                onClick = { navController.navigate("/entries/add") },
                                modifier = Modifier.scale(1.0f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Entry"
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        modifier = Modifier.padding(innerPadding),
                        navController = navController,
                        startDestination = "/login"
                    ) {
                        composable(route = "/login") {
                            val uiState by pinViewModel.uiState.collectAsState()

                            PinLockScreen(
                                state = uiState,
                                onDigitClick = { digit -> pinViewModel.onDigitEntered(digit) },
                                onDeleteClick = { pinViewModel.onDelete() }
                            )
                        }
                        composable(route = "/entries") {
                            DiaryListScreen(
                                listViewModel = listViewModel,
                                onEntryClick = { entry ->
                                    navController.navigate("/entries/edit/${entry.id}")
                                }
                            )
                        }
                        composable(route = "/entries/add") {
                            DiaryAddScreen(
                                addViewModel = addViewModel,
                                onEntryAdded = {
                                    navController.popBackStack(
                                        route = "/entries",
                                        inclusive = false
                                    )
                                }
                            )
                        }
                        composable(
                            route = "/entries/edit/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val entryId = backStackEntry.arguments?.getString("id") ?: ""
                            DiaryEditScreen(
                                editViewModel = editViewModel,
                                entryId = entryId,
                                onEntrySavedOrDeleted = {
                                    navController.popBackStack(
                                        route = "/entries",
                                        inclusive = false
                                    )
                                }
                            )
                        }
                        composable(route = "/entries/map") {
                            DiaryMapScreen(mapViewModel = mapViewModel)
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        pinViewModel.lockSession()
    }
}

package pl.edu.pja.kdudek.diaryapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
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
import pl.edu.pja.kdudek.diaryapp.ui.view.DiaryTopBar
import pl.edu.pja.kdudek.diaryapp.ui.view.PhotoEditScreen
import pl.edu.pja.kdudek.diaryapp.ui.view.PinLockScreen
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryAddViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryEditViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryListViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryMapViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.PhotoEditViewModel
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.PinViewModel
import pl.edu.pja.kdudek.diaryapp.util.decodeToUri

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val pinViewModel: PinViewModel by viewModels()
    private val listViewModel: DiaryListViewModel by viewModels()
    private val addViewModel: DiaryAddViewModel by viewModels()
    private val editViewModel: DiaryEditViewModel by viewModels()
    private val mapViewModel: DiaryMapViewModel by viewModels()
    private val photoEditViewModel: PhotoEditViewModel by viewModels()
    private val locPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }
    private lateinit var navController: NavHostController

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiaryAppTheme {
                val navController = rememberNavController()
                this@MainActivity.navController = navController
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                Scaffold(
                    topBar = {
                        if (currentRoute == "/entries") {
                            DiaryTopBar(onMapClick = { navController.navigate("/entries/map") })
                        }
                    },
                    floatingActionButton = {
                        if (currentRoute == "/entries") {
                            SmallFloatingActionButton(
                                onClick = { navController.navigate("/entries/add") }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = getString(R.string.add_entry_desc)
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
                            PinLockScreen(
                                viewModel = pinViewModel,
                                onUnlock = {
                                    locPermission.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_BACKGROUND_LOCATION
                                        )
                                    )
                                    navController.navigate("/entries") {
                                        popUpTo("/login") { inclusive = true }
                                    }
                                }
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
                                navController = navController,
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
                                navController = navController,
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
                        composable(
                            route = "/entries/photoEdit?uri={uri}",
                            arguments = listOf(
                                navArgument("uri") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { backStackEntry ->
                            val encoded = backStackEntry.arguments?.getString("uri")
                            val initialUri = encoded?.decodeToUri()
                            PhotoEditScreen(
                                initialUri = initialUri,
                                onSave = { uri ->
                                    navController.previousBackStackEntry
                                        ?.savedStateHandle
                                        ?.set("photoUri", uri.toString())
                                    navController.popBackStack()
                                },
                                onCancel = { navController.popBackStack() },
                                viewModel = photoEditViewModel
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onPause() {
        pinViewModel.lockSession()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (!pinViewModel.isUnlocked() && ::navController.isInitialized) {
            val currentRoute = navController.currentDestination?.route
            if (currentRoute != "/login" && currentRoute?.startsWith("/entries/photoEdit") == false) {
                navController.navigate("/login") {
                    popUpTo("/login") { inclusive = true }
                }
            }
        }
    }
}

package com.example.nammapustaka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nammapustaka.ui.LibraryViewModel
import com.example.nammapustaka.ui.LibraryViewModelFactory
import com.example.nammapustaka.ui.screens.BookCatalogScreen
import com.example.nammapustaka.ui.screens.LeaderboardScreen
import com.example.nammapustaka.ui.screens.ScannerScreen
import com.example.nammapustaka.ui.screens.StudentsScreen
import com.example.nammapustaka.ui.theme.NammaPustakaTheme

class MainActivity : ComponentActivity() {
    private val viewModel: LibraryViewModel by viewModels {
        LibraryViewModelFactory((application as NammaPustakaApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NammaPustakaTheme {
                MainScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: LibraryViewModel) {
    val navController = rememberNavController()
    val studentName by viewModel.currentStudentName.collectAsState()
    val students by viewModel.allStudents.collectAsState(initial = emptyList())
    var expanded by remember { mutableStateOf(false) }
    
    val items = listOf(
        Screen.Catalog,
        Screen.Scanner,
        Screen.Leaderboard,
        Screen.Students
    )

    Scaffold(
        topBar = {
            Column(modifier = Modifier.padding(top = 48.dp, start = 16.dp, end = 16.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Active Student") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        students.forEach { student ->
                            DropdownMenuItem(
                                text = { Text(student.name) },
                                onClick = {
                                    viewModel.setStudentName(student.name)
                                    expanded = false
                                }
                            )
                        }
                        if (students.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No students found. Add one in 'Students' tab") },
                                onClick = { expanded = false }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Catalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Catalog.route) {
                BookCatalogScreen(
                    viewModel = viewModel,
                    onBookClick = { /* Navigate to Detail */ }
                )
            }
            composable(Screen.Scanner.route) {
                ScannerScreen(onQrScanned = { barcodeValue ->
                    viewModel.borrowBookByBarcode(barcodeValue, studentName)
                    navController.navigate(Screen.Catalog.route)
                })
            }
            composable(Screen.Leaderboard.route) {
                LeaderboardScreen(viewModel = viewModel)
            }
            composable(Screen.Students.route) {
                StudentsScreen(viewModel = viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Catalog : Screen("catalog", "Catalog", Icons.Default.Home)
    object Scanner : Screen("scanner", "Scanner", Icons.Default.QrCodeScanner)
    object Leaderboard : Screen("leaderboard", "Leader", Icons.AutoMirrored.Filled.List)
    object Students : Screen("students", "Students", Icons.Default.People)
}

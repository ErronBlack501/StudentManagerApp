package com.example.studentmanagerapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.studentmanagerapp.ui.theme.StudentManagerAppTheme
import kotlinx.coroutines.launch

sealed class Screen(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    object Statistics : Screen("statistics", "Statistiques", Icons.Filled.BarChart)
    object Students : Screen("students", "Étudiants", Icons.Filled.People)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentManagerAppTheme {
                MainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    val navController = rememberNavController()
    val items = listOf(Screen.Statistics, Screen.Students)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Shared student state
    val students = remember { mutableStateListOf<Student>() }
    val showAddDialogState = remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    fun refreshData() {
        scope.launch {
            isRefreshing = true
            try {
                val response = RetrofitClient.instance.getStudents()
                students.clear()
                students.addAll(response.data)
            } catch (e: Exception) {
                Log.e("MainActivity", "Error fetching students", e)
                Toast.makeText(context, "Erreur de chargement", Toast.LENGTH_SHORT).show()
            } finally {
                isRefreshing = false
            }
        }
    }

    // Initial load
    LaunchedEffect(Unit) {
        refreshData()
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentRoute) {
                            Screen.Statistics.route -> "Statistiques"
                            Screen.Students.route -> "Étudiants"
                            else -> "EtuManager"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentRoute == screen.route,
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
        },
        floatingActionButton = {
            if (currentRoute == Screen.Students.route) {
                FloatingActionButton(
                    onClick = { showAddDialogState.value = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Ajouter un étudiant")
                }
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { refreshData() },
            modifier = Modifier.padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Students.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Statistics.route) {
                    StatisticsScreen(students = students)
                }
                composable(Screen.Students.route) {
                    StudentsScreen(
                        students = students,
                        showAddDialog = showAddDialogState.value,
                        onDismissDialog = { showAddDialogState.value = false },
                        onStudentAdded = { student ->
                            scope.launch {
                                try {
                                    val response = RetrofitClient.instance.addStudent(StrapiRequest(student))
                                    students.add(response.data)
                                    showAddDialogState.value = false
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onStudentUpdated = { index, student ->
                            val docId = students[index].documentId
                            if (docId != null) {
                                scope.launch {
                                    try {
                                        val response = RetrofitClient.instance.updateStudent(docId, StrapiRequest(student))
                                        students[index] = response.data
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Erreur lors de la modification", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        onStudentDeleted = { index ->
                            val docId = students[index].documentId
                            if (docId != null) {
                                scope.launch {
                                    try {
                                        RetrofitClient.instance.deleteStudent(docId)
                                        students.removeAt(index)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

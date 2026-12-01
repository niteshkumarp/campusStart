
package com.nitesh.campusstart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nitesh.campusstart.ui.theme.CampusStartTheme
import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(
    name = "campus_preferences"
)

private val COMPLETED_TASKS_KEY =
    stringSetPreferencesKey("completed_tasks")

val Navy = Color(0xFF173B70)
val Blue = Color(0xFF2457A7)
val Background = Color(0xFFF5F7FB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CampusStartTheme {
                CampusApp()
            }
        }
    }
}


@Composable
fun CampusApp() {
    val navController = rememberNavController()
    var isLoggedIn by remember { mutableStateOf(false) }
    var studentName by remember { mutableStateOf("") }

    val items = listOf(
        Triple("Home", "home", "🏠"),
        Triple("Campus", "campus", "🏫"),
        Triple("Documents", "documents", "📄"),
        Triple("Tasks", "tasks", "✅"),
        Triple("AI Assistant", "ai", "🤖")
    )

    val currentRoute = navController
        .currentBackStackEntryAsState().value
        ?.destination?.route

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (isLoggedIn) {
                NavigationBar(
                    containerColor = Color.White
                ) {
                    items.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.second,
                            onClick = {
                                navController.navigate(item.second) {
                                    popUpTo("home") {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Text(
                                    text = item.third,
                                    fontSize = 20.sp
                                )
                            },
                            label = {
                                Text(item.first)
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(padding)
        ) {

            composable("login") {
                LoginScreen(
                    onLoginSuccess = { response ->
                        studentName = response
                            .getJSONObject("student")
                            .getString("fullName")

                        isLoggedIn = true

                        navController.navigate("home") {
                            popUpTo("login") {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    }
                )
            }

            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate("login") {
                            popUpTo("register") {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable("home") {
                HomeScreen(studentName = studentName)
            }

            composable("campus") {
                CampusGuideScreen()
            }

            composable("documents") {
                DocumentsScreen()
            }

            composable("tasks") {
                TasksScreen()
            }

            composable("ai") {
                AiAssistantScreen()
            }
        }
    }
}


@Composable
fun ScreenHeading(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier.padding(bottom = 20.dp)
    ) {
        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = subtitle,
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}


@Composable
fun HomeScreen(studentName: String)  {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "CampusStart 🎓",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Text(
            text = "Your campus journey starts here!",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Blue
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp)
            ) {
                Text(
                    text = "Welcome, $studentName! 👋",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Everything you need to begin your college life, all in one place.",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Explore CampusStart",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Spacer(modifier = Modifier.height(12.dp))

        FeatureCard(
            "🏫",
            "Campus Guide",
            "Explore campus buildings and facilities."
        )

        FeatureCard(
            "📄",
            "Important Documents",
            "Find admission and student document guidance."
        )

        FeatureCard(
            "🤖",
            "AI Campus Assistant",
            "Get answers to your campus-related questions."
        )

        FeatureCard(
            "✅",
            "First Week Tasks",
            "Keep track of your onboarding activities."
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Made for students, by students ❤️",
            color = Color.Gray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun CampusGuideScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ScreenHeading(
            "Campus Guide 🏫",
            "Discover important places on campus."
        )

        FeatureCard(
            "📚",
            "Central Library",
            "A place to study, read books and access learning resources."
        )

        FeatureCard(
            "🏢",
            "Academic Blocks",
            "Find classrooms, laboratories and academic departments."
        )

        FeatureCard(
            "🏥",
            "Medical Centre",
            "Find basic healthcare and medical assistance."
        )

        FeatureCard(
            "🍽️",
            "Cafeteria",
            "Explore food and refreshment facilities."
        )

        FeatureCard(
            "🏦",
            "Administrative Office",
            "Get help with admission and student administration."
        )

        Text(
            text = "Note: Confirm actual campus locations with your university.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Composable
fun DocumentsScreen() {
    val documents = listOf(
        "Admission Letter",
        "Student ID Card",
        "Academic Certificates",
        "Passport-size Photographs",
        "Fee Payment Receipt",
        "Identity Proof"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ScreenHeading(
            "Documents 📄",
            "Keep your important student documents ready."
        )

        documents.forEach { document ->
            FeatureCard(
                "📁",
                document,
                "Check the university requirements and keep a copy ready."
            )
        }

        Text(
            text = "Document requirements may vary by university and admission category.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun TasksScreen() {

    val tasks = listOf(
        "Visit the academic block",
        "Collect your student ID card",
        "Explore the library",
        "Visit the cafeteria",
        "Meet your academic mentor"
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val completedTasksFlow = remember {
        context.dataStore.data.map { preferences ->
            preferences[COMPLETED_TASKS_KEY] ?: emptySet()
        }
    }

    val completedTasks by completedTasksFlow.collectAsState(
        initial = emptySet()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {

        ScreenHeading(
            title = "First Week Tasks",
            subtitle = "Complete these activities to get started."
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "${completedTasks.size} of ${tasks.size} completed",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = {
                completedTasks.size.toFloat() / tasks.size
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        tasks.forEachIndexed { index, task ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Checkbox(
                    checked = index.toString() in completedTasks,
                    onCheckedChange = { checked ->

                        scope.launch {
                            context.dataStore.edit { preferences ->

                                val updatedTasks =
                                    (preferences[COMPLETED_TASKS_KEY]
                                        ?: emptySet()).toMutableSet()

                                if (checked) {
                                    updatedTasks.add(index.toString())
                                } else {
                                    updatedTasks.remove(index.toString())
                                }

                                preferences[COMPLETED_TASKS_KEY] =
                                    updatedTasks
                            }
                        }
                    }
                )

                Text(
                    text = task,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun FeatureCard(
    emoji: String,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = emoji,
                fontSize = 30.sp
            )

            Spacer(modifier = Modifier.width(15.dp))

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Navy
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

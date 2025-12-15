package eu.tutorials.mentalwellnesstracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.mentalwellnesstracker.data.repository.MentalHealthRepository
import com.example.mentalwellnesstracker.ui.navigation.AppNavigation
import com.example.mentalwellnesstracker.ui.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.mentalwellnesstracker.ui.theme.MentalWellnessTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MentalWellnessTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val auth = remember { FirebaseAuth.getInstance() }
                    val firestore = remember { FirebaseFirestore.getInstance() }

                    val repository = remember {
                        MentalHealthRepository(firestore, auth)
                    }

                    // --- 3. Determine Start Destination based on Auth State ---
                    val startDestination = if (auth.currentUser == null) {
                        Screen.Login.route
                    } else {
                        Screen.Home.route
                    }
                    AppNavigation(
                        repository = repository,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}
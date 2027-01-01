package com.nova.voice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val Night = Color(0xFF08080B)
private val CardNight = Color(0xFF121218)
private val Neon = Color(0xFF9B5CFF)
private val Silver = Color(0xFFE7E5ED)
private val MutedSilver = Color(0xFFA6A3AF)
private val ErrorRed = Color(0xFFFF5364)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Night,
                    contentColor = Silver
                ) {
                    NovaApp()
                }
            }
        }
    }
}

private enum class EntryPage { START, CREATE, HOME }
@Composable
private fun NovaApp() {
    val auth = remember { Firebase.auth }
    var user by remember { mutableStateOf(auth.currentUser) }
    var page by remember { mutableStateOf(EntryPage.START) }
    var selectedTab by remember { mutableStateOf(NovaTab.HOME) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    when {
        user != null -> MainShell(
            userId = user!!.uid,
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            onLogout = { auth.signOut(); page = EntryPage.START }
        )
        page == EntryPage.CREATE -> CreateAccountScreen(
            onBack = { page = EntryPage.START },
            onCreated = { page = EntryPage.HOME }
        )
        else -> StartScreen(
            onCreate = { page = EntryPage.CREATE },
            onLogin = { email, password, done -> signIn(auth, email, password, done) }
        )
    }
}

@Composable
private fun StartScreen(
    onCreate: () -> Unit,
    onLogin: (String, String, (String?) -> Unit) -> Unit
) {
    var showLogin by remember { mutableStateOf(false) }
    var legalText by remember { mutableStateOf<String?>(null) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visiblePassword by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = CardNight,
            border = BorderStroke(2.dp, Neon)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("N", color = Neon, fontSize = 58.sp, fontWeight = FontWeight.Black)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("NOVA", color = Silver, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("VOICE", color = MutedSilver, fontSize = 12.sp, letterSpacing = 4.sp)
        Spacer(Modifier.height(44.dp))
        NeonButton("Login", enabled = !busy) { showLogin = true; error = null }
        Spacer(Modifier.height(12.dp))
        OutlineButton("Create Account", onClick = onCreate)
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = { legalText = "Privacy Policy" }) { Text("Privacy Policy", color = MutedSilver) }
            Text("·", color = MutedSilver, modifier = Modifier.align(Alignment.CenterVertically))
            TextButton(onClick = { legalText = "Terms of Service" }) { Text("Terms", color = MutedSilver) }
        }
        Spacer(Modifier.weight(0.5f))
    }

    if (showLogin) {
        AlertDialog(
            onDismissRequest = { showLogin = false },
            containerColor = CardNight,
            title = { Text("Login", color = Silver) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    NovaField("Email / Login ID", email, { email = it }, singleLine = true)
                    NovaField(
                        "Password", password, { password = it }, singleLine = true,
                        visualTransformation = if (visiblePassword) VisualTransformation.None else PasswordVisualTransformation()
                    )
                    TextButton(onClick = { visiblePassword = !visiblePassword }) {
                        Text(if (visiblePassword) "Hide password" else "Show password", color = Neon)
                    }
                    TextButton(onClick = {
                        if (email.isBlank()) error = "Enter your account email first."
                        else {
                            busy = true
                            Firebase.auth.sendPasswordResetEmail(email.trim())
                                .addOnCompleteListener { result ->
                                    busy = false
                                    error = if (result.isSuccessful) "Password reset email sent." else result.exception?.localizedMessage
                                }
                        }
                    }) { Text("Forgot password?", color = Neon) }
                    error?.let { Text(it, color = ErrorRed, fontSize = 13.sp) }
                }
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        onLogin(email, password) { result ->
                            busy = false
                            if (result == null) showLogin = false else error = result
                        }
                    }
                }) { Text(if (busy) "Please wait…" else "Login", color = Neon) }
            },
            dismissButton = { TextButton(onClick = { showLogin = false }) { Text("Cancel", color = MutedSilver) } }
        )
    }
    legalText?.let { title ->
        AlertDialog(
            onDismissRequest = { legalText = null },
            containerColor = CardNight,
            title = { Text(title, color = Silver) },
            text = {
                Text(
                    "NOVA Voice account and community terms must be published by the service owner before public launch. " +
                        "This starter build does not collect or publish social content.",
                    color = MutedSilver,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = { TextButton(onClick = { legalText = null }) { Text("Close", color = Neon) } }
        )
    }
}

@Composable
private fun CreateAccountScreen(onBack: () -> Unit, onCreated: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("Pakistan") }
    var gender by remember { mutableStateOf("Not specified") }
    var birthday by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("English") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("‹", fontSize = 28.sp, color = Silver) }
            Text("Create Profile", color = Silver, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        }
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            Text("Profile photo can be added after account setup.", color = MutedSilver, fontSize = 13.sp)
            NovaField("Name", name, { name = it }, singleLine = true)
            NovaField("Email", email, { email = it.trim() }, singleLine = true)
            NovaField("Password (at least 6 characters)", password, { password = it }, singleLine = true, visualTransformation = PasswordVisualTransformation())
            NovaField("Gender", gender, { gender = it }, singleLine = true)
            NovaField("Country", country, { country = it }, singleLine = true)
            NovaField("Language", language, { language = it }, singleLine = true)
            NovaField("Birthday (YYYY-MM-DD, must be 18+)", birthday, { birthday = it }, singleLine = true)
            error?.let { Text(it, color = ErrorRed, fontSize = 13.sp) }
            Spacer(Modifier.height(12.dp))
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            NeonButton(if (busy) "Creating…" else "Done", enabled = !busy) {
                val validation = validateProfile(name, email, password, birthday)
                if (validation != null) {
                    error = validation
                } else {
                    busy = true
                    error = null
                    scope.launch {
                        val result = createAccount(
                            auth = Firebase.auth,
                            name = name.trim(),
                            email = email.trim(),
                            password = password,
                            gender = gender.trim(),
                            country = country.trim(),
                            language = language.trim(),
                            birthday = birthday.trim()
                        )
                        busy = false
                        if (result == null) onCreated() else error = result
                    }
                }
            }
        }
    }
}

@Composable
@Composable
private fun NovaField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, color = MutedSilver) },
        singleLine = singleLine,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun NeonButton(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Silver, disabledContainerColor = Neon.copy(alpha = 0.45f))
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun OutlineButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Neon),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon)
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

private suspend fun createAccount(
    auth: FirebaseAuth,
    name: String,
    email: String,
    password: String,
    gender: String,
    country: String,
    language: String,
    birthday: String
): String? {
    var createdUser: FirebaseUser? = null
    return try {
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val firebaseUser = authResult.user ?: return "Account created without a user ID. Please contact support."
        createdUser = firebaseUser
        val uid = firebaseUser.uid
        Firebase.firestore.collection("users").document(uid).set(
            mapOf(
                "userId" to "NOVA${uid.uppercase()}",
                "name" to name,
                "email" to email,
                "gender" to gender,
                "country" to country,
                "language" to language,
                "birthday" to birthday,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        null
    } catch (exception: Exception) {
        val errorMessage = exception.localizedMessage ?: "Account creation failed."
        try {
            createdUser?.delete()?.await()
            errorMessage
        } catch (cleanupException: Exception) {
            "$errorMessage Profile setup failed and authentication cleanup also failed: " +
                (cleanupException.localizedMessage ?: "unknown cleanup error")
        }
    }
}

private fun signIn(auth: FirebaseAuth, email: String, password: String, done: (String?) -> Unit) {
    auth.signInWithEmailAndPassword(email.trim(), password)
        .addOnCompleteListener { result ->
            done(if (result.isSuccessful) null else result.exception?.localizedMessage ?: "Login failed.")
        }
}

private fun validateProfile(name: String, email: String, password: String, birthday: String): String? {
    if (name.isBlank()) return "Enter your name."
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) return "Enter a valid email address."
    if (password.length < 6) return "Password must contain at least 6 characters."
    val date = runCatching { java.time.LocalDate.parse(birthday.trim()) }.getOrNull()
        ?: return "Enter your birthday as YYYY-MM-DD."
    if (date.isAfter(java.time.LocalDate.now().minusYears(18))) return "You must be at least 18 years old."
    return null
}

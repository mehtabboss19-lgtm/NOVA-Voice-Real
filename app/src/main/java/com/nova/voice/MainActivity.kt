package com.nova.voice

import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import coil.compose.AsyncImage
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage
import io.livekit.android.LiveKit
import io.livekit.android.room.Room
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

private val Ink = Color(0xFF08080B)
private val Card = Color(0xFF15151B)
private val Silver = Color(0xFFE6E6EB)
private val SoftSilver = Color(0xFFAAAAB5)
private val Violet = Color(0xFF8A35FF)
private val Red = Color(0xFFE54455)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent { NovaApp() }
    }
}

private data class Profile(
    val uid: String,
    val name: String,
    val photo: String,
    val level: Long,
    val coins: Long,
    val diamonds: Long,
    val bio: String
)

private data class VoiceRoom(
    val id: String,
    val name: String,
    val topic: String,
    val ownerId: String,
    val ownerName: String,
    val ownerPhoto: String,
    val capacity: Long,
    val privateRoom: Boolean
)

private data class RoomMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String
)

private data class Moment(
    val id: String,
    val ownerId: String,
    val ownerName: String,
    val ownerPhoto: String,
    val caption: String,
    val photoUrls: List<String>,
    val likes: Long,
    val likedBy: List<String>
)

private sealed interface Destination {
    data object Home : Destination
    data object Moments : Destination
    data object Messages : Destination
    data object Mine : Destination
    data class Room(val room: VoiceRoom) : Destination
    data class Chat(val chatId: String, val otherUid: String, val otherName: String) : Destination
    data class Detail(val title: String) : Destination
}

@Composable
private fun NovaApp() {
    val context = LocalContext.current
    var firebaseReady by remember { mutableStateOf(FirebaseApp.getApps(context).isNotEmpty()) }
    var previewMode by remember { mutableStateOf(false) }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            secondary = Red,
            background = Ink,
            surface = Card,
            onPrimary = Silver,
            onBackground = Silver,
            onSurface = Silver
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            if (previewMode) {
                FeaturePanel(
                    userId = "",
                    selectedTab = NovaTab.HOME,
                    onTabSelected = {},
                    onLogout = { previewMode = false },
                    previewAudit = true
                )
            } else if (firebaseReady) {
                ConnectedNovaApp()
            } else {
                FirebaseSetupScreen(onPreviewLogin = { previewMode = true })
            }
        }
    }
}

@Composable
private fun ConnectedNovaApp() {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val storage = remember { FirebaseStorage.getInstance() }
    val functions = remember { FirebaseFunctions.getInstance() }
    var firebaseUser by remember { mutableStateOf(auth.currentUser) }
    var profile by remember { mutableStateOf<Profile?>(null) }
    var destination by remember { mutableStateOf<Destination>(Destination.Home) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseUser = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    DisposableEffect(firebaseUser?.uid) {
        val user = firebaseUser
        if (user == null) {
            profile = null
            onDispose { }
        } else {
            val registration = db.collection("users").document(user.uid)
                .addSnapshotListener { snap, exception ->
                    if (exception != null) {
                        error = exception.message
                    } else if (snap != null && snap.exists()) {
                        profile = snap.toProfile(user.uid)
                    }
                }
            onDispose { registration.remove() }
        }
    }

    when {
        firebaseUser == null -> AuthScreen(
                    busy = busy,
                    error = error,
                    onClearError = { error = null },
                    onLogin = { email, password ->
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                auth.signInWithEmailAndPassword(email.trim(), password).await()
                            } catch (e: Exception) {
                                error = e.localizedMessage ?: "Sign in failed."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    onRegister = { name, email, password ->
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
                                    ?: throw IllegalStateException("Account creation returned no user.")
                                val profileName = if (user.email.equals(NovaOwnerConfig.EMAIL, ignoreCase = true)) {
                                    NovaOwnerConfig.DISPLAY_NAME
                                } else {
                                    name
                                }
                                createProfile(db, user, profileName)
                            } catch (e: Exception) {
                                error = e.localizedMessage ?: "Account creation failed."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    onGuest = {
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                val user = auth.signInAnonymously().await().user
                                    ?: throw IllegalStateException("Guest sign in returned no user.")
                                createProfile(db, user, "NOVA Guest")
                            } catch (e: Exception) {
                                error = e.localizedMessage ?: "Guest sign in failed."
                            } finally {
                                busy = false
                            }
                        }
                    },
                    onResetPassword = { email ->
                        scope.launch {
                            busy = true
                            error = null
                            try {
                                require(email.contains("@")) { "Enter your account email first." }
                                auth.sendPasswordResetEmail(email.trim()).await()
                                error = "Password reset email sent."
                            } catch (e: Exception) {
                                error = e.localizedMessage ?: "Could not send reset email."
                            } finally {
                                busy = false
                            }
                        }
                    }
                )
        profile == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Violet)
        }
        else -> MainShell(
                    context = context,
                    db = db,
                    storage = storage,
                    functions = functions,
                    profile = profile!!,
                    destination = destination,
                    onNavigate = { destination = it },
                    onSignOut = {
                        auth.signOut()
                        destination = Destination.Home
                    },
                    onError = { error = it },
                    error = error
        )
    }
}

private suspend fun createProfile(db: FirebaseFirestore, user: FirebaseUser, name: String) {
    val ref = db.collection("users").document(user.uid)
    if (ref.get().await().exists()) return
    ref.set(
        mapOf(
            "uid" to user.uid,
            "name" to name.trim().ifBlank { "NOVA User" },
            "photoUrl" to "",
            "bio" to "",
            "level" to 1,
            "coins" to 0,
            "diamonds" to 0,
            "role" to "USER",
            "createdAt" to FieldValue.serverTimestamp()
        )
    ).await()
}

private fun DocumentSnapshot.toProfile(uid: String) = Profile(
    uid = uid,
    name = getString("name").orEmpty().ifBlank { "NOVA User" },
    photo = getString("photoUrl").orEmpty(),
    level = getLong("level") ?: 1,
    coins = getLong("coins") ?: 0,
    diamonds = getLong("diamonds") ?: 0,
    bio = getString("bio").orEmpty()
)

@Composable
private fun FirebaseSetupScreen(onPreviewLogin: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NovaMark(120)
        Spacer(Modifier.height(20.dp))
        Text("NOVA Voice", color = Silver, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            "Real login is not configured in this build. You can enter the local audit preview without creating an account.",
            color = SoftSilver,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Preview Login", onClick = onPreviewLogin)
        Spacer(Modifier.height(12.dp))
        Text(
            "Preview only: no Firebase account, server, voice, or payments. Nothing is saved.",
            color = SoftSilver,
            textAlign = TextAlign.Center,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun AuthScreen(
    busy: Boolean,
    error: String?,
    onClearError: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onGuest: () -> Unit,
    onResetPassword: (String) -> Unit
) {
    var createMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(NovaOwnerConfig.EMAIL) }
    var password by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NovaMark(120)
        Spacer(Modifier.height(14.dp))
        Text("NOVA Voice", color = Silver, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Text("Owner account: ${NovaOwnerConfig.DISPLAY_NAME}", color = SoftSilver, fontSize = 12.sp)
        Spacer(Modifier.height(24.dp))
        if (createMode) {
            NovaField(name, { name = it }, "Name")
            Spacer(Modifier.height(10.dp))
        }
        NovaField(email, { email = it }, "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(10.dp))
        NovaField(password, { password = it }, "Password", keyboardType = KeyboardType.Password, secret = true)
        Spacer(Modifier.height(14.dp))
        PrimaryButton(if (createMode) "Create account" else "Login", enabled = !busy) {
            onClearError()
            if (createMode) onRegister(name, email, password) else onLogin(email, password)
        }
        if (!createMode) {
            TextButton(onClick = { onResetPassword(email) }) {
                Text("Forgot password?", color = SoftSilver)
            }
        }
        SecondaryButton(if (createMode) "Back to login" else "Create account") {
            createMode = !createMode
            onClearError()
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onGuest) { Text("Continue as Guest", color = Silver) }
        Text(
            "Account owner: ${NovaOwnerConfig.DISPLAY_NAME} · ${NovaOwnerConfig.EMAIL}. Owner permissions must be assigned securely by the backend.",
            color = SoftSilver,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (busy) CircularProgressIndicator(color = Violet, modifier = Modifier.padding(8.dp).size(24.dp))
        error?.let { Text(it, color = Red, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp)) }
    }
}

@Composable
private fun MainShell(
    context: Context,
    db: FirebaseFirestore,
    storage: FirebaseStorage,
    functions: FirebaseFunctions,
    profile: Profile,
    destination: Destination,
    onNavigate: (Destination) -> Unit,
    onSignOut: () -> Unit,
    onError: (String) -> Unit,
    error: String?
) {
    var selected by remember(destination) {
        mutableStateOf(
            when (destination) {
                Destination.Moments -> "Moment"
                Destination.Messages, is Destination.Chat -> "Message"
                Destination.Mine, is Destination.Detail -> "Mine"
                else -> "Home"
            }
        )
    }
    Scaffold(
        containerColor = Ink,
        bottomBar = {
            if (destination !is Destination.Room && destination !is Destination.Chat && destination !is Destination.Detail) {
                Row(
                    Modifier.fillMaxWidth().height(60.dp).background(Ink)
                        .border(width = 1.dp, color = Violet, shape = RoundedCornerShape(0.dp)),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        Triple("Home", Icons.Default.Home, Destination.Home),
                        Triple("Moment", Icons.Default.Favorite, Destination.Moments),
                        Triple("Message", Icons.Default.Chat, Destination.Messages),
                        Triple("Mine", Icons.Default.Person, Destination.Mine)
                    ).forEach { (label, icon, target) ->
                        Column(
                            Modifier.weight(1f).height(56.dp).clickable {
                                selected = label
                                onNavigate(target)
                            },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(icon, contentDescription = label, tint = if (selected == label) Violet else SoftSilver, modifier = Modifier.size(24.dp))
                            Text(label, color = if (selected == label) Violet else SoftSilver, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    ) { inset ->
        Box(Modifier.fillMaxSize().padding(inset)) {
            when (val page = destination) {
                Destination.Home -> HomePage(db, profile, onNavigate, onError)
                Destination.Moments -> MomentsPage(db, storage, profile, onError)
                Destination.Messages -> MessagesPage(db, profile, onNavigate, onError)
                Destination.Mine -> MinePage(db, storage, profile, onNavigate, onSignOut, onError)
                is Destination.Room -> VoiceRoomPage(context, db, functions, profile, page.room, onNavigate, onError)
                is Destination.Chat -> DirectChatPage(db, profile, page, onNavigate, onError)
                is Destination.Detail -> DetailPage(db, profile, page.title, onNavigate, onSignOut, onError)
            }
            error?.let {
                Text(
                    it,
                    color = Red,
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Card).padding(10.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun HomePage(
    db: FirebaseFirestore,
    profile: Profile,
    onNavigate: (Destination) -> Unit,
    onError: (String) -> Unit
) {
    val rooms = remember { mutableStateListOf<VoiceRoom>() }
    var query by remember { mutableStateOf("") }
    var create by remember { mutableStateOf(false) }
    var roomName by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("10") }
    val scope = rememberCoroutineScope()

    DisposableEffect(db) {
        val registration = db.collection("rooms").whereEqualTo("active", true)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) onError(exception.localizedMessage ?: "Could not load rooms.")
                else {
                    rooms.clear()
                    snapshot?.documents?.mapNotNullTo(rooms) { it.toVoiceRoom() }
                }
            }
        onDispose { registration.remove() }
    }

    Column(Modifier.fillMaxSize()) {
        Header("NOVA Voice")
        OutlinedTextField(
            query,
            { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(56.dp),
            placeholder = { Text("Search room name or ID") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Popular Rooms", color = Silver, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            PrimaryButton("+ Create", modifier = Modifier.width(110.dp)) { create = true }
        }
        Spacer(Modifier.height(8.dp))
        val filtered = rooms.filter { it.name.contains(query, true) || it.id.contains(query, true) }
        if (filtered.isEmpty()) {
            EmptyState("No rooms yet", "Create a room to be the first host.")
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { room ->
                    RoomCard(room) { onNavigate(Destination.Room(room)) }
                }
            }
        }
    }

    if (create) {
        AlertDialog(
            onDismissRequest = { create = false },
            containerColor = Card,
            title = { Text("Create room", color = Silver) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NovaField(roomName, { roomName = it }, "Room name")
                    NovaField(topic, { topic = it }, "Topic")
                    NovaField(capacity, { capacity = it }, "Seats: 5, 10, 15, 20, 25, 30", keyboardType = KeyboardType.Number)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            val allowedSeats = setOf(5, 10, 15, 20, 25, 30)
                            val parsedCapacity = capacity.toIntOrNull()
                            require(roomName.isNotBlank()) { "Room name is required." }
                            require(parsedCapacity != null && parsedCapacity in allowedSeats) {
                                "Choose 5, 10, 15, 20, 25, or 30 seats."
                            }
                            val ref = db.collection("rooms").document()
                            val room = VoiceRoom(
                                ref.id, roomName.trim(), topic.trim(), profile.uid, profile.name,
                                profile.photo, parsedCapacity.toLong(), false
                            )
                            db.runTransaction { transaction ->
                                transaction.set(ref, mapOf(
                                    "name" to room.name,
                                    "topic" to room.topic,
                                    "ownerId" to room.ownerId,
                                    "ownerName" to room.ownerName,
                                    "ownerPhoto" to room.ownerPhoto,
                                    "capacity" to room.capacity,
                                    "private" to false,
                                    "active" to true,
                                    "createdAt" to FieldValue.serverTimestamp()
                                ))
                                transaction.set(ref.collection("seats").document("1"), mapOf(
                                    "uid" to profile.uid,
                                    "name" to profile.name,
                                    "photoUrl" to profile.photo,
                                    "seatNumber" to 1,
                                    "host" to true
                                ))
                            }.await()
                            create = false
                            roomName = ""
                            topic = ""
                            onNavigate(Destination.Room(room))
                        } catch (e: Exception) {
                            onError(e.localizedMessage ?: "Room could not be created.")
                        }
                    }
                }) { Text("Create", color = Violet) }
            },
            dismissButton = { TextButton(onClick = { create = false }) { Text("Cancel", color = SoftSilver) } }
        )
    }
}

private fun DocumentSnapshot.toVoiceRoom() = VoiceRoom(
    id = id,
    name = getString("name").orEmpty(),
    topic = getString("topic").orEmpty(),
    ownerId = getString("ownerId").orEmpty(),
    ownerName = getString("ownerName").orEmpty(),
    ownerPhoto = getString("ownerPhoto").orEmpty(),
    capacity = getLong("capacity") ?: 10,
    privateRoom = getBoolean("private") ?: false
)

@Composable
private fun RoomCard(room: VoiceRoom, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(room.ownerPhoto, room.ownerName, 52)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(room.name, color = Silver, fontWeight = FontWeight.SemiBold)
            Text(room.topic.ifBlank { "Room ${room.id.take(8)}" }, color = SoftSilver, fontSize = 12.sp)
            Text("Host: ${room.ownerName}", color = Violet, fontSize = 11.sp)
        }
        Text("JOIN", color = Silver, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(18.dp)).background(Violet).padding(horizontal = 14.dp, vertical = 9.dp))
    }
}

@Composable
private fun VoiceRoomPage(
    context: Context,
    db: FirebaseFirestore,
    functions: FirebaseFunctions,
    profile: Profile,
    roomInfo: VoiceRoom,
    onNavigate: (Destination) -> Unit,
    onError: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var room by remember { mutableStateOf<Room?>(null) }
    var speaking by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val seats = remember { mutableStateListOf<Pair<Int, Map<String, Any>>>() }
    val messages = remember { mutableStateListOf<RoomMessage>() }
    val seatRef = remember { db.collection("rooms").document(roomInfo.id).collection("seats") }
    val messageRef = remember { db.collection("rooms").document(roomInfo.id).collection("messages") }

    LaunchedEffect(roomInfo.id, profile.uid) {
        try {
            room = connectLiveKit(context, functions, roomInfo.id)
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Could not connect to room audio.")
        }
    }

    DisposableEffect(roomInfo.id) {
        onDispose {
            scope.launch {
                room?.disconnect()
            }
        }
    }

    DisposableEffect(roomInfo.id) {
        val seatsRegistration = seatRef.addSnapshotListener { snapshot, exception ->
            if (exception != null) onError(exception.localizedMessage ?: "Could not load seats.")
            else {
                seats.clear()
                snapshot?.documents?.forEach { doc ->
                    val num = doc.getLong("seatNumber")?.toInt()
                    val uid = doc.getString("uid")
                    if (num != null && uid != null) {
                        seats.add(num to mapOf(
                            "uid" to uid,
                            "name" to doc.getString("name").orEmpty(),
                            "photoUrl" to doc.getString("photoUrl").orEmpty(),
                            "host" to (doc.getBoolean("host") ?: false),
                            "locked" to (doc.getBoolean("locked") ?: false)
                        ))
                    }
                }
            }
        }
        val messagesRegistration = messageRef.orderBy("createdAt", Query.Direction.ASCENDING).limitToLast(60)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) onError(exception.localizedMessage ?: "Could not load room chat.")
                else {
                    messages.clear()
                    snapshot?.documents?.forEach { doc ->
                        messages.add(RoomMessage(
                            doc.id,
                            doc.getString("senderId").orEmpty(),
                            doc.getString("senderName").orEmpty(),
                            doc.getString("text").orEmpty()
                        ))
                    }
                }
            }
        onDispose {
            seatsRegistration.remove()
            messagesRegistration.remove()
        }
    }

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) scope.launch {
            try {
                val liveRoom = room ?: throw IllegalStateException("Room audio is not connected.")
                liveRoom.localParticipant.setMicrophoneEnabled(true)
                speaking = true
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Live audio could not connect.")
            }
        }
        else onError("Microphone permission is required to speak.")
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().height(56.dp).background(Ink).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                scope.launch {
                    room?.disconnect()
                    room = null
                    onNavigate(Destination.Home)
                }
            }) { Icon(Icons.Default.ArrowBack, "Back", tint = Silver) }
            Column(Modifier.weight(1f)) {
                Text(roomInfo.name, color = Silver, fontWeight = FontWeight.Bold)
                Text("Room ID ${roomInfo.id.take(12)}", color = SoftSilver, fontSize = 11.sp)
            }
            Text("⋮", color = Silver, fontSize = 23.sp, modifier = Modifier.clickable { onNavigate(Destination.Detail("Room settings")) }.padding(horizontal = 8.dp))
        }
        Text(roomInfo.topic, color = SoftSilver, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
            item {
                val capacity = roomInfo.capacity.coerceIn(5, 30).toInt()
                val hostSeat = seats.firstOrNull { it.first == 1 }
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("HOST", color = Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    SeatItem(1, hostSeat?.second, speaking, onTap = {
                        if (hostSeat?.second?.get("uid") == profile.uid) {
                            onError("The host seat stays occupied while this room is active.")
                        } else {
                            scope.launch { toggleSeat(db, roomInfo, profile, 1, onError) }
                        }
                    })
                }
                val otherSeats = (2..capacity).toList().chunked(3)
                otherSeats.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        row.forEach { number ->
                            val seat = seats.firstOrNull { it.first == number }
                            SeatItem(number, seat?.second, false, onTap = {
                                if (seat?.second?.get("uid") == profile.uid) {
                                    scope.launch {
                                        try {
                                            seatRef.document(number.toString()).delete().await()
                                            room?.disconnect()
                                            room = connectLiveKit(context, functions, roomInfo.id)
                                            speaking = false
                                        } catch (e: Exception) {
                                            onError(e.localizedMessage ?: "Could not leave seat.")
                                        }
                                    }
                                } else {
                                    scope.launch {
                                        toggleSeat(db, roomInfo, profile, number, onError)
                                        room?.disconnect()
                                        room = connectLiveKit(context, functions, roomInfo.id)
                                    }
                                }
                            })
                        }
                        repeat(3 - row.size) { Spacer(Modifier.width(84.dp)) }
                    }
                }
            }
            items(messages, key = { it.id }) { item ->
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text(item.senderName, color = Violet, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(item.text, color = Silver, fontSize = 13.sp)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().background(Card).padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (speaking) {
                    scope.launch {
                        try {
                            room?.localParticipant?.setMicrophoneEnabled(false)
                            speaking = false
                        } catch (e: Exception) {
                            onError(e.localizedMessage ?: "Microphone could not be muted.")
                        }
                    }
                } else {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PermissionChecker.PERMISSION_GRANTED
                    if (granted) {
                        scope.launch {
                            try {
                                val liveRoom = room ?: throw IllegalStateException("Room audio is not connected.")
                                liveRoom.localParticipant.setMicrophoneEnabled(true)
                                speaking = true
                            } catch (e: Exception) {
                                onError(e.localizedMessage ?: "Microphone could not be enabled.")
                            }
                        }
                    } else {
                        micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            }) {
                Icon(Icons.Default.Mic, "Microphone", tint = if (speaking) Violet else SoftSilver)
            }
            OutlinedTextField(
                message,
                { message = it },
                modifier = Modifier.weight(1f).height(54.dp),
                placeholder = { Text("Say something") },
                singleLine = true
            )
            IconButton(onClick = {
                val text = message.trim()
                if (text.isNotEmpty()) {
                    scope.launch {
                        try {
                            messageRef.add(mapOf(
                                "senderId" to profile.uid,
                                "senderName" to profile.name,
                                "text" to text,
                                "createdAt" to FieldValue.serverTimestamp()
                            )).await()
                            message = ""
                        } catch (e: Exception) {
                            onError(e.localizedMessage ?: "Message could not be sent.")
                        }
                    }
                }
            }) { Icon(Icons.Default.Send, "Send message", tint = Violet) }
        }
    }
}

private suspend fun connectLiveKit(
    context: Context,
    functions: FirebaseFunctions,
    roomId: String
): Room {
    val response = functions.getHttpsCallable(VoiceConfig.TOKEN_FUNCTION)
        .call(mapOf("roomId" to roomId)).await().getData() as? Map<*, *>
        ?: throw IllegalStateException("Token service returned an invalid response.")
    val serverUrl = response["serverUrl"] as? String
        ?: throw IllegalStateException("Token service returned no server URL.")
    val token = response["token"] as? String
        ?: throw IllegalStateException("Token service returned no participant token.")
    val liveRoom = LiveKit.create(context)
    try {
        liveRoom.connect(serverUrl, token)
        return liveRoom
    } catch (e: Exception) {
        liveRoom.disconnect()
        throw e
    }
}

private suspend fun toggleSeat(db: FirebaseFirestore, room: VoiceRoom, profile: Profile, number: Int, onError: (String) -> Unit) {
    try {
        val roomRef = db.collection("rooms").document(room.id)
        val seatRef = roomRef.collection("seats").document(number.toString())
        db.runTransaction { tx ->
            val current = tx.get(seatRef)
            if (current.exists()) {
                require(current.getString("uid") == profile.uid) { "That seat is already occupied." }
                tx.delete(seatRef)
            } else {
                tx.set(seatRef, mapOf(
                    "uid" to profile.uid,
                    "name" to profile.name,
                    "photoUrl" to profile.photo,
                    "seatNumber" to number,
                    "host" to false,
                    "locked" to false,
                    "joinedAt" to FieldValue.serverTimestamp()
                ))
            }
        }.await()
    } catch (e: Exception) {
        onError(e.localizedMessage ?: "Could not change seat.")
    }
}

@Composable
private fun SeatItem(number: Int, user: Map<String, Any>?, speaking: Boolean, onTap: () -> Unit) {
    Column(
        Modifier.width(84.dp).padding(vertical = 5.dp).clickable(onClick = onTap),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(60.dp).border(2.dp, if (speaking) Violet else if (user != null) Violet.copy(alpha = .7f) else SoftSilver, CircleShape)
                .padding(3.dp).background(Card, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (user != null) Avatar(user["photoUrl"] as? String ?: "", user["name"] as? String ?: "", 52)
            else Icon(Icons.Default.Add, "Take seat $number", tint = SoftSilver)
        }
        Text(user?.get("name") as? String ?: "Seat $number", color = if (speaking) Violet else Silver, fontSize = 10.sp, maxLines = 1)
        Text(if (speaking) "MIC ON" else if (user == null) "EMPTY" else "MIC OFF", color = if (speaking) Violet else SoftSilver, fontSize = 8.sp)
    }
}

@Composable
private fun MomentsPage(
    db: FirebaseFirestore,
    storage: FirebaseStorage,
    profile: Profile,
    onError: (String) -> Unit
) {
    val moments = remember { mutableStateListOf<Moment>() }
    val scope = rememberCoroutineScope()
    var caption by remember { mutableStateOf("") }
    var selectedPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var posting by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { selectedPhotos = it.take(3) }

    DisposableEffect(db) {
        val registration = db.collection("moments").orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50).addSnapshotListener { snapshot, exception ->
                if (exception != null) onError(exception.localizedMessage ?: "Could not load moments.")
                else {
                    moments.clear()
                    snapshot?.documents?.forEach { doc ->
                        moments.add(Moment(
                            id = doc.id,
                            ownerId = doc.getString("ownerId").orEmpty(),
                            ownerName = doc.getString("ownerName").orEmpty(),
                            ownerPhoto = doc.getString("ownerPhoto").orEmpty(),
                            caption = doc.getString("caption").orEmpty(),
                            photoUrls = doc.get("photoUrls") as? List<String> ?: emptyList(),
                            likes = doc.getLong("likes") ?: 0,
                            likedBy = doc.get("likedBy") as? List<String> ?: emptyList()
                        ))
                    }
                }
            }
        onDispose { registration.remove() }
    }

    Column(Modifier.fillMaxSize()) {
        Header("Moment")
        Column(Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp)).background(Card).padding(14.dp)) {
            NovaField(caption, { caption = it }, "Write a caption")
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SecondaryButton("Choose up to 3 photos", Modifier.weight(1f)) { picker.launch("image/*") }
                Spacer(Modifier.width(8.dp))
                PrimaryButton("Post", enabled = !posting) {
                    if (caption.isBlank() && selectedPhotos.isEmpty()) {
                        onError("Add a caption or at least one photo.")
                    } else {
                        posting = true
                        scope.launch {
                            try {
                                val photoUrls = selectedPhotos.mapIndexed { index, uri ->
                                    val ref = storage.reference.child("moments/${profile.uid}/${UUID.randomUUID()}-$index")
                                    ref.putFile(uri).await()
                                    ref.downloadUrl.await().toString()
                                }
                                db.collection("moments").add(mapOf(
                                    "ownerId" to profile.uid,
                                    "ownerName" to profile.name,
                                    "ownerPhoto" to profile.photo,
                                    "caption" to caption.trim(),
                                    "photoUrls" to photoUrls,
                                    "likes" to 0,
                                    "likedBy" to emptyList<String>(),
                                    "createdAt" to FieldValue.serverTimestamp()
                                )).await()
                                caption = ""
                                selectedPhotos = emptyList()
                            } catch (e: Exception) {
                                onError(e.localizedMessage ?: "Moment could not be posted.")
                            } finally {
                                posting = false
                            }
                        }
                    }
                }
            }
            selectedPhotos.forEach { Text(it.lastPathSegment ?: "Photo selected", color = SoftSilver, fontSize = 11.sp) }
        }
        if (moments.isEmpty()) {
            EmptyState("No moments yet", "Share a photo or caption to start the feed.")
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(moments, key = { it.id }) { item ->
                    MomentCard(db, item, profile, onError)
                }
            }
        }
    }
}

@Composable
private fun MomentCard(db: FirebaseFirestore, moment: Moment, profile: Profile, onError: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(moment.ownerPhoto, moment.ownerName, 40)
            Spacer(Modifier.width(10.dp))
            Text(moment.ownerName, color = Silver, fontWeight = FontWeight.SemiBold)
        }
        if (moment.caption.isNotBlank()) {
            Text(moment.caption, color = Silver, modifier = Modifier.padding(vertical = 10.dp))
        }
        moment.photoUrls.forEach { url ->
            AsyncImage(
                model = url,
                contentDescription = "Moment photo",
                modifier = Modifier.fillMaxWidth().height(280.dp).padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp))
            )
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = {
                scope.launch {
                    try {
                        val ref = db.collection("moments").document(moment.id)
                        db.runTransaction { transaction ->
                            val snapshot = transaction.get(ref)
                            val likedBy = snapshot.get("likedBy") as? List<String> ?: emptyList()
                            if (profile.uid in likedBy) {
                                transaction.update(ref, "likedBy", FieldValue.arrayRemove(profile.uid))
                                transaction.update(ref, "likes", FieldValue.increment(-1))
                            } else {
                                transaction.update(ref, "likedBy", FieldValue.arrayUnion(profile.uid))
                                transaction.update(ref, "likes", FieldValue.increment(1))
                            }
                        }.await()
                    } catch (e: Exception) {
                        onError(e.localizedMessage ?: "Like could not be saved.")
                    }
                }
            }) {
                Text(if (profile.uid in moment.likedBy) "♥ Liked" else "♡ Like", color = if (profile.uid in moment.likedBy) Violet else Silver)
            }
            Text("${moment.likes} likes", color = SoftSilver, fontSize = 12.sp)
        }
    }
}

@Composable
private fun MessagesPage(db: FirebaseFirestore, profile: Profile, onNavigate: (Destination) -> Unit, onError: (String) -> Unit) {
    val chats = remember { mutableStateListOf<DocumentSnapshot>() }
    val scope = rememberCoroutineScope()
    var searchUid by remember { mutableStateOf("") }
    DisposableEffect(profile.uid) {
        val registration = db.collection("chats").whereArrayContains("participantIds", profile.uid)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) onError(exception.localizedMessage ?: "Could not load messages.")
                else {
                    chats.clear()
                    snapshot?.documents?.let(chats::addAll)
                }
            }
        onDispose { registration.remove() }
    }
    Column(Modifier.fillMaxSize()) {
        Header("Messages")
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            NovaField(searchUid, { searchUid = it }, "Find a user by permanent ID", Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            PrimaryButton("Chat", Modifier.width(80.dp)) {
                scope.launch {
                    try {
                        val uid = searchUid.trim()
                        require(uid.isNotBlank() && uid != profile.uid) { "Enter another user's ID." }
                        val user = db.collection("users").document(uid).get().await()
                        require(user.exists()) { "No account found for that ID." }
                        val ids = listOf(profile.uid, uid).sorted()
                        val chatId = ids.joinToString("_")
                        db.collection("chats").document(chatId).set(mapOf(
                            "participantIds" to ids,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ), com.google.firebase.firestore.SetOptions.merge()).await()
                        onNavigate(Destination.Chat(chatId, uid, user.getString("name").orEmpty()))
                    } catch (e: Exception) {
                        onError(e.localizedMessage ?: "Could not open chat.")
                    }
                }
            }
        }
        if (chats.isEmpty()) EmptyState("No conversations", "Search for a user ID to start a private chat.")
        else LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            items(chats, key = { it.id }) { chat ->
                val participants = chat.get("participantIds") as? List<String> ?: emptyList()
                val otherUid = participants.firstOrNull { it != profile.uid }.orEmpty()
                Row(
                    Modifier.fillMaxWidth().clickable {
                        scope.launch {
                            try {
                                val other = db.collection("users").document(otherUid).get().await()
                                onNavigate(Destination.Chat(chat.id, otherUid, other.getString("name").orEmpty()))
                            } catch (e: Exception) {
                                onError(e.localizedMessage ?: "Could not open conversation.")
                            }
                        }
                    }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar("", otherUid.take(6), 52)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(chat.getString("lastSenderName") ?: otherUid.take(12), color = Silver, fontWeight = FontWeight.SemiBold)
                        Text(chat.getString("lastMessage") ?: "Start a conversation", color = SoftSilver, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectChatPage(
    db: FirebaseFirestore,
    profile: Profile,
    destination: Destination.Chat,
    onNavigate: (Destination) -> Unit,
    onError: (String) -> Unit
) {
    val messages = remember { mutableStateListOf<RoomMessage>() }
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    val ref = remember(destination.chatId) { db.collection("chats").document(destination.chatId) }
    DisposableEffect(destination.chatId) {
        val registration = ref.collection("messages").orderBy("createdAt", Query.Direction.ASCENDING).limitToLast(100)
            .addSnapshotListener { snapshot, exception ->
                if (exception != null) onError(exception.localizedMessage ?: "Could not load chat.")
                else {
                    messages.clear()
                    snapshot?.documents?.forEach { doc ->
                        messages.add(RoomMessage(doc.id, doc.getString("senderId").orEmpty(), doc.getString("senderName").orEmpty(), doc.getString("text").orEmpty()))
                    }
                }
            }
        onDispose { registration.remove() }
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onNavigate(Destination.Messages) }) { Icon(Icons.Default.ArrowBack, "Back", tint = Silver) }
            Text(destination.otherName.ifBlank { destination.otherUid.take(12) }, color = Silver, fontWeight = FontWeight.Bold)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), reverseLayout = false) {
            items(messages, key = { it.id }) { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (item.senderId == profile.uid) Arrangement.End else Arrangement.Start) {
                    Text(
                        item.text,
                        color = Silver,
                        modifier = Modifier.padding(vertical = 4.dp).clip(RoundedCornerShape(14.dp))
                            .background(if (item.senderId == profile.uid) Violet else Card).padding(12.dp)
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().background(Card).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            NovaField(text, { text = it }, "Message", Modifier.weight(1f))
            IconButton(onClick = {
                val message = text.trim()
                if (message.isNotEmpty()) scope.launch {
                    try {
                        val ids = listOf(profile.uid, destination.otherUid).sorted()
                        db.runBatch { batch ->
                            batch.set(ref.collection("messages").document(), mapOf(
                                "senderId" to profile.uid,
                                "senderName" to profile.name,
                                "text" to message,
                                "createdAt" to FieldValue.serverTimestamp()
                            ))
                            batch.set(ref, mapOf(
                                "participantIds" to ids,
                                "lastMessage" to message,
                                "lastSenderName" to profile.name,
                                "updatedAt" to FieldValue.serverTimestamp()
                            ), com.google.firebase.firestore.SetOptions.merge())
                        }.await()
                        text = ""
                    } catch (e: Exception) {
                        onError(e.localizedMessage ?: "Message could not be sent.")
                    }
                }
            }) { Icon(Icons.Default.Send, "Send", tint = Violet) }
        }
    }
}

@Composable
private fun MinePage(
    db: FirebaseFirestore,
    storage: FirebaseStorage,
    profile: Profile,
    onNavigate: (Destination) -> Unit,
    onSignOut: () -> Unit,
    onError: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf(false) }
    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photoUri = it }
    Column(Modifier.fillMaxSize()) {
        Header("Mine")
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Card).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.clickable { picker.launch("image/*") }) {
                    Avatar(photoUri?.toString() ?: profile.photo, profile.name, 80)
                    Text("Edit", color = Violet, fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomCenter).background(Ink.copy(alpha = .8f)))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(profile.name, color = Silver, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("ID: ${profile.uid}", color = SoftSilver, fontSize = 11.sp)
                    Text("Level ${profile.level}", color = Violet, fontSize = 12.sp)
                }
                TextButton(onClick = { editing = true }) { Text("Edit profile", color = Violet) }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BalanceTile("Coin", profile.coins, Modifier.weight(1f))
                BalanceTile("Diamond", profile.diamonds, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            val menuItems = listOf("VIP", "Store", "My Family", "Settings", "Wallet history", "Rank", "Tasks", "My Rooms", "More NOVA features")
            menuItems.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { title ->
                        SecondaryButton(title, Modifier.weight(1f)) { onNavigate(Destination.Detail(title)) }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            TextButton(onClick = onSignOut) { Text("Log out", color = Red) }
        }
    }
    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            containerColor = Card,
            title = { Text("Edit profile", color = Silver) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NovaField(name, { name = it }, "Name")
                    NovaField(bio, { bio = it }, "Bio")
                    SecondaryButton("Choose profile photo") { picker.launch("image/*") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            require(name.isNotBlank()) { "Name cannot be empty." }
                            val photoUrl = photoUri?.let { uri ->
                                val ref = storage.reference.child("users/${profile.uid}/profile")
                                ref.putFile(uri).await()
                                ref.downloadUrl.await().toString()
                            }
                            val updates = mutableMapOf<String, Any>(
                                "name" to name.trim(),
                                "bio" to bio.trim(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                            if (photoUrl != null) updates["photoUrl"] = photoUrl
                            db.collection("users").document(profile.uid).update(updates).await()
                            editing = false
                            photoUri = null
                        } catch (e: Exception) {
                            onError(e.localizedMessage ?: "Profile could not be saved.")
                        }
                    }
                }) { Text("Save", color = Violet) }
            },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancel", color = SoftSilver) } }
        )
    }
}

@Composable
private fun DetailPage(
    db: FirebaseFirestore,
    profile: Profile,
    title: String,
    onNavigate: (Destination) -> Unit,
    onSignOut: () -> Unit,
    onError: (String) -> Unit
) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onNavigate(Destination.Mine) }) { Icon(Icons.Default.ArrowBack, "Back", tint = Silver) }
            Text(title, color = Silver, fontWeight = FontWeight.Bold)
        }
        when (title) {
            "More NOVA features" -> FeaturePanel(
                userId = profile.uid,
                selectedTab = NovaTab.MINE,
                onTabSelected = {},
                onLogout = onSignOut,
                showHeader = false
            )
            "Settings" -> Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Push notifications", color = Silver, modifier = Modifier.weight(1f))
                    androidx.compose.material3.Switch(checked = notificationsEnabled, onCheckedChange = { enabled ->
                        notificationsEnabled = enabled
                        scope.launch {
                            try {
                                db.collection("users").document(profile.uid).update("notificationsEnabled", enabled).await()
                            } catch (e: Exception) {
                                onError(e.localizedMessage ?: "Setting could not be saved.")
                            }
                        }
                    })
                }
                SecondaryButton("Log out", Modifier.fillMaxWidth()) { onSignOut() }
            }
            "My Rooms" -> UserRooms(db, profile)
            "Wallet history" -> WalletHistory(db, profile)
            "VIP", "Store", "My Family", "Rank", "Tasks" -> {
                val collection = when (title) {
                    "VIP" -> "vip"
                    "Store" -> "store"
                    "My Family" -> "families"
                    "Rank" -> "rankings"
                    else -> "tasks"
                }
                FirestoreRecords(db, collection, profile.uid, title)
            }
            else -> EmptyState(title, "No records are available.")
        }
    }
}

@Composable
private fun UserRooms(db: FirebaseFirestore, profile: Profile) {
    val rooms = remember { mutableStateListOf<VoiceRoom>() }
    DisposableEffect(profile.uid) {
        val registration = db.collection("rooms").whereEqualTo("ownerId", profile.uid).addSnapshotListener { snapshot, _ ->
            rooms.clear()
            snapshot?.documents?.mapNotNullTo(rooms) { it.toVoiceRoom() }
        }
        onDispose { registration.remove() }
    }
    if (rooms.isEmpty()) EmptyState("No rooms created", "Your hosted rooms will appear here.")
    else LazyColumn { items(rooms, key = { it.id }) { Text(it.name, color = Silver, modifier = Modifier.padding(16.dp)) } }
}

@Composable
private fun WalletHistory(db: FirebaseFirestore, profile: Profile) {
    val records = remember { mutableStateListOf<DocumentSnapshot>() }
    DisposableEffect(profile.uid) {
        val registration = db.collection("users").document(profile.uid).collection("walletHistory")
            .orderBy("createdAt", Query.Direction.DESCENDING).limit(100).addSnapshotListener { snapshot, _ ->
                records.clear()
                snapshot?.documents?.let(records::addAll)
            }
        onDispose { registration.remove() }
    }
    if (records.isEmpty()) EmptyState("No wallet activity", "Wallet history is empty.")
    else LazyColumn { items(records, key = { it.id }) { record ->
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(record.getString("type").orEmpty(), color = Silver)
            Text("${record.getLong("amount") ?: 0} · ${record.getString("status").orEmpty()}", color = SoftSilver, fontSize = 12.sp)
        }
    } }
}

@Composable
private fun FirestoreRecords(db: FirebaseFirestore, collection: String, uid: String, title: String) {
    val records = remember { mutableStateListOf<DocumentSnapshot>() }
    DisposableEffect(collection, uid) {
        val registration = db.collection(collection).whereEqualTo("ownerId", uid)
            .addSnapshotListener { snapshot, _ ->
                records.clear()
                snapshot?.documents?.let(records::addAll)
            }
        onDispose { registration.remove() }
    }
    if (records.isEmpty()) EmptyState("No $title", "There are no $title records for this account.")
    else LazyColumn { items(records, key = { it.id }) { record ->
        Text(record.getString("name") ?: record.getString("title") ?: record.id, color = Silver, modifier = Modifier.padding(16.dp))
    } }
}

@Composable
private fun Header(title: String) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).background(Ink).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Silver, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NovaMark(diameter: Int) {
    Box(
        Modifier.size(diameter.dp).background(Brush.linearGradient(listOf(Violet, Color(0xFF451287))), CircleShape)
            .padding(3.dp).background(Ink, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Mic, "NOVA Voice", tint = Silver, modifier = Modifier.size((diameter / 2).dp))
    }
}

@Composable
private fun Avatar(url: String, label: String, size: Int) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(Card), contentAlignment = Alignment.Center) {
        if (url.startsWith("http")) {
            AsyncImage(model = url, contentDescription = "$label profile photo", modifier = Modifier.fillMaxSize().clip(CircleShape))
        } else {
            Text(label.take(1).uppercase().ifBlank { "N" }, color = Silver, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NovaField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false
) {
    var showSecret by remember(label) { mutableStateOf(false) }
    OutlinedTextField(
        value,
        onValueChange,
        modifier = modifier.height(56.dp),
        placeholder = { Text(label, color = SoftSilver) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (secret && !showSecret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        trailingIcon = if (secret) {
            {
                TextButton(onClick = { showSecret = !showSecret }) {
                    Text(if (showSecret) "Hide" else "Show", color = Violet)
                }
            }
        } else {
            null
        }
    )
}

@Composable
private fun PrimaryButton(
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Violet, contentColor = Silver)
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SecondaryButton(
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(label, color = Violet)
    }
}

@Composable
private fun BalanceTile(label: String, balance: Long, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Card).padding(14.dp)) {
        Text(label, color = SoftSilver, fontSize = 12.sp)
        Text(balance.toString(), color = if (label == "Diamond") Red else Silver, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = Silver, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = SoftSilver, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

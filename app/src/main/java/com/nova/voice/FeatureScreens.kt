package com.nova.voice

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class NovaTab(val title: String) {
    HOME("Home"), MOMENT("Moment"), MESSAGE("Message"), MINE("Mine")
}

internal enum class NovaPage(val title: String) {
    ROOT(""),
    AUDIT_MAP("Audit map"),
    COMPLETE_PROFILE("Complete profile"),
    POPULAR("Popular"),
    FAVORITES("Favorite"),
    EXPLORE("Explore"),
    EVENTS("Events"),
    ROOM_SETTINGS("Room settings"),
    NOT_IMPLEMENTED("Not implemented"),
    CREATE_ROOM("Create room"),
    VOICE_ROOM("Voice room"),
    GIFT_PANEL("Gifts"),
    MOMENTS("Moment"),
    NEW_MOMENT("Create photo post"),
    WALLET("Wallet"),
    RECHARGE("Recharge"),
    WITHDRAW("Withdrawal"),
    HISTORY("Wallet history"),
    STORE("Store"),
    BACKPACK("Backpack"),
    VIP("VIP"),
    FAMILY("Family"),
    TASKS("Tasks"),
    LEVELS("Level"),
    RANKS("Rank"),
    FOLLOWERS("Followers"),
    FOLLOWING("Following"),
    FRIENDS("Friends"),
    PROFILE("Edit profile"),
    SETTINGS("Settings"),
    NOTIFICATIONS("Notifications"),
    PRIVACY("Privacy"),
    BLOCKED("Blocked users"),
    LANGUAGE("Language"),
    ABOUT("About NOVA"),
    CENTER("Center panel"),
    HOST_CENTER("Host center"),
    AGENCY("Agency"),
    ADMIN("Management"),
    SEARCH("Search")
}

private val Ink = Color(0xFF08080B)
private val Panel = Color(0xFF14141B)
private val Purple = Color(0xFF9B5CFF)
private val WhiteSilver = Color(0xFFE7E5ED)
private val SoftSilver = Color(0xFFA6A3AF)
private val RedDiamond = Color(0xFFFF5364)

@Composable
internal fun FeaturePanel(
    userId: String,
    selectedTab: NovaTab,
    onTabSelected: (NovaTab) -> Unit,
    onLogout: () -> Unit,
    showHeader: Boolean = true,
    previewAudit: Boolean = false
) {
    var page by remember { mutableStateOf(NovaPage.ROOT) }
    var activeTab by remember { mutableStateOf(selectedTab) }
    var roomSeatCount by remember { mutableStateOf(10) }
    var unavailableFeature by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        if (showHeader || page != NovaPage.ROOT) {
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (page != NovaPage.ROOT) {
                    TextButton(onClick = { page = NovaPage.ROOT }) { Text("‹", fontSize = 25.sp, color = WhiteSilver) }
                    Text(page.title, color = WhiteSilver, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                } else {
                    Text(if (previewAudit) "AUDIT PREVIEW" else "NOVA", color = WhiteSilver, fontSize = if (previewAudit) 15.sp else 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    if (previewAudit) {
                        TextButton(onClick = { page = NovaPage.AUDIT_MAP }) { Text("Audit map", color = Purple) }
                        TextButton(onClick = onLogout) { Text("Exit", color = RedDiamond) }
                    } else {
                        TextButton(onClick = { page = NovaPage.SEARCH }) { Text("⌕", color = WhiteSilver, fontSize = 22.sp) }
                        TextButton(onClick = { page = NovaPage.NOTIFICATIONS }) { Text("♧", color = WhiteSilver, fontSize = 20.sp) }
                        TextButton(onClick = { page = NovaPage.RANKS }) { Text("★", color = WhiteSilver, fontSize = 18.sp) }
                    }
                }
            }
        }
        if (showHeader || page != NovaPage.ROOT) Surface(Modifier.fillMaxWidth().height(1.dp), color = Purple) {}
        if (previewAudit && page == NovaPage.ROOT) {
            InfoCard("LOCAL PREVIEW · no account, backend calls, microphone, payments, or saved data")
        }
        Box(Modifier.weight(1f)) {
            when (page) {
                NovaPage.ROOT -> when (activeTab) {
                    NovaTab.HOME -> HomeScreen(onOpen = { page = it }, previewAudit = previewAudit)
                    NovaTab.MOMENT -> MomentScreen(onOpen = { page = it })
                    NovaTab.MESSAGE -> MessageScreen()
                    NovaTab.MINE -> MineScreen(userId, onOpen = { page = it }, onLogout = onLogout, previewAudit = previewAudit)
                }
                NovaPage.AUDIT_MAP -> AuditMapScreen(
                    onOpen = { page = it },
                    onOpenRoom = { seats -> roomSeatCount = seats; page = NovaPage.VOICE_ROOM },
                    onOpenTab = { tab -> activeTab = tab; page = NovaPage.ROOT },
                    onMissing = { feature -> unavailableFeature = feature; page = NovaPage.NOT_IMPLEMENTED }
                )
                NovaPage.COMPLETE_PROFILE -> CompleteProfilePreview(onDone = { page = NovaPage.ROOT })
                NovaPage.POPULAR -> PreviewSection("Popular", "Popular room feed", "No room data in local preview.")
                NovaPage.FAVORITES -> PreviewSection("Favorite", "Favorite rooms", "Favorite rooms are not implemented.")
                NovaPage.EXPLORE -> PreviewSection("Explore", "Explore categories", "Explore feed is not implemented.")
                NovaPage.EVENTS -> PreviewSection("Events", "Events", "Events are not implemented.")
                NovaPage.ROOM_SETTINGS -> PreviewSection("Room settings", "Room moderation controls", "Room settings and admin permissions are not implemented.")
                NovaPage.NOT_IMPLEMENTED -> PreviewSection(unavailableFeature, "Not implemented", "This screen/action is not built yet. No data was changed.")
                NovaPage.CREATE_ROOM -> CreateRoomScreen(
                    previewAudit = previewAudit,
                    onOpenRoom = { seats -> roomSeatCount = seats; page = NovaPage.VOICE_ROOM }
                )
                NovaPage.VOICE_ROOM -> VoiceRoomScreen(
                    seatCount = roomSeatCount,
                    onOpenGifts = { page = NovaPage.GIFT_PANEL },
                    onOpenSettings = { page = NovaPage.ROOM_SETTINGS }
                )
                NovaPage.GIFT_PANEL -> GiftPanelScreen()
                NovaPage.MOMENTS -> MomentScreen(onOpen = { page = it })
                NovaPage.NEW_MOMENT -> NewMomentScreen()
                NovaPage.WALLET -> WalletScreen(onOpen = { page = it })
                NovaPage.RECHARGE -> RechargeScreen()
                NovaPage.WITHDRAW -> WithdrawalScreen()
                NovaPage.HISTORY -> SimpleFeatureScreen(
                    title = "Wallet history",
                    description = "Coin and Diamond transaction records will appear after the verified wallet service is connected.",
                    items = listOf("Coin history", "Diamond history")
                )
                NovaPage.STORE -> StoreScreen()
                NovaPage.BACKPACK -> SimpleFeatureScreen("Backpack", "Owned frames and profile effects appear here.", listOf("Frames", "Entry effects", "Chat bubbles", "VIP tags"))
                NovaPage.VIP -> SimpleFeatureScreen("VIP", "Membership, expiry and benefits are loaded from the account service.", listOf("Membership status", "Benefits", "Renewal"))
                NovaPage.FAMILY -> SimpleFeatureScreen("Family", "Family profile, members, invitations and family room.", listOf("My family", "Invitations", "Family room"))
                NovaPage.TASKS -> SimpleFeatureScreen("Tasks", "Progress and rewards are provided by the service; no sample rewards are shown.", listOf("Daily tasks", "Progress", "Claimable rewards"))
                NovaPage.LEVELS -> SimpleFeatureScreen("Level", "Sending, receiving and lucky-charm levels are tracked separately.", listOf("Sending level", "Receiving level", "Lucky charm level"))
                NovaPage.RANKS -> RankScreen()
                NovaPage.FOLLOWERS -> SimpleFeatureScreen("Followers", "Your follower list appears when the social service is connected.")
                NovaPage.FOLLOWING -> SimpleFeatureScreen("Following", "Accounts you follow appear here.")
                NovaPage.FRIENDS -> SimpleFeatureScreen("Friends", "Accepted friends appear here.")
                NovaPage.PROFILE -> EditProfileScreen(userId)
                NovaPage.SETTINGS -> SettingsScreen(onOpen = { page = it }, onLogout = onLogout)
                NovaPage.NOTIFICATIONS -> NotificationSettingsScreen()
                NovaPage.PRIVACY -> SimpleFeatureScreen("Privacy", "Control account visibility and message permissions.")
                NovaPage.BLOCKED -> SimpleFeatureScreen("Blocked users", "Blocked accounts appear here.")
                NovaPage.LANGUAGE -> LanguageScreen()
                NovaPage.ABOUT -> SimpleFeatureScreen("About NOVA Voice", "Audio-first social app. Video calls and private calls are not part of NOVA Voice.", listOf("Version 0.1.0", "Privacy policy", "Terms of service"))
                NovaPage.CENTER -> RolesScreen()
                NovaPage.HOST_CENTER -> SimpleFeatureScreen("Host center", "Host profile, room, activity, earnings and targets.", listOf("Host profile", "My room", "Host activity", "Earning", "Target progress", "Agency details"))
                NovaPage.AGENCY -> SimpleFeatureScreen("Agency", "Agency and host records are shown after role permissions are configured.")
                NovaPage.ADMIN -> RolesScreen()
                NovaPage.SEARCH -> SearchScreen()
                NovaPage.ROOT -> Unit
            }
        }
        if (page == NovaPage.ROOT) {
            BottomBar(activeTab) {
                activeTab = it
                onTabSelected(it)
            }
        }
    }
}

@Composable
private fun BottomBar(selected: NovaTab, onSelect: (NovaTab) -> Unit) {
    Column {
        Surface(Modifier.fillMaxWidth().height(1.dp), color = Purple) {}
        Row(Modifier.fillMaxWidth().height(59.dp), verticalAlignment = Alignment.CenterVertically) {
            NovaTab.entries.forEach { tab ->
                val color = if (selected == tab) Purple else SoftSilver
                Column(
                    Modifier.weight(1f).height(59.dp).clickable { onSelect(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(tab.title.take(1), color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tab.title, color = color, fontSize = 10.sp)
                }
            }
        }
    }
}

private data class PreviewRoute(
    val title: String,
    val status: String,
    val page: NovaPage? = null,
    val tab: NovaTab? = null
)

@Composable
private fun AuditMapScreen(
    onOpen: (NovaPage) -> Unit,
    onOpenRoom: (Int) -> Unit,
    onOpenTab: (NovaTab) -> Unit,
    onMissing: (String) -> Unit
) {
    val routes = listOf(
        PreviewRoute("Complete Profile", "Form preview", NovaPage.COMPLETE_PROFILE),
        PreviewRoute("Home · Hot", "Empty state", tab = NovaTab.HOME),
        PreviewRoute("Popular", "Not implemented", NovaPage.POPULAR),
        PreviewRoute("Favorite", "Not implemented", NovaPage.FAVORITES),
        PreviewRoute("Explore", "Not implemented", NovaPage.EXPLORE),
        PreviewRoute("Events", "Not implemented", NovaPage.EVENTS),
        PreviewRoute("Search", "Input preview", NovaPage.SEARCH),
        PreviewRoute("Create Room", "Form preview", NovaPage.CREATE_ROOM),
        PreviewRoute("Voice Room · 5 seats", "Layout preview"),
        PreviewRoute("Voice Room · 25 seats", "Layout preview"),
        PreviewRoute("Voice Room · 30 seats", "Layout preview"),
        PreviewRoute("Room Settings", "Not implemented", NovaPage.ROOM_SETTINGS),
        PreviewRoute("Gift Catalog", "Catalog preview", NovaPage.GIFT_PANEL),
        PreviewRoute("Moment Feed", "Empty state", tab = NovaTab.MOMENT),
        PreviewRoute("Create Photo Moment", "Not implemented", NovaPage.NEW_MOMENT),
        PreviewRoute("Moment comments / share / save / gift", "Not implemented"),
        PreviewRoute("Messages · Chats / Room / System / Requests", "Empty state", tab = NovaTab.MESSAGE),
        PreviewRoute("Mine", "Profile and settings", tab = NovaTab.MINE),
        PreviewRoute("Voice note / unread / friend requests", "Not implemented"),
        PreviewRoute("Mine · Profile", "Profile preview", NovaPage.PROFILE),
        PreviewRoute("Wallet / Recharge / Withdrawal / History", "Service required", NovaPage.WALLET),
        PreviewRoute("Store / Backpack / VIP / Family / Tasks / Level / Rank", "Layouts only", NovaPage.STORE),
        PreviewRoute("Settings / Notifications / Privacy / Language", "Local controls", NovaPage.SETTINGS),
        PreviewRoute("18-role Management Center", "Not implemented", NovaPage.CENTER),
        PreviewRoute("Owner / Agency / Host panels and audit logs", "Not implemented")
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        InfoCard("Audit index · screens marked Not implemented are explicitly unavailable. Preview changes are never saved.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(routes) { route ->
                Surface(
                    Modifier.fillMaxWidth().clickable {
                        when {
                            route.title.contains("5 seats") -> onOpenRoom(5)
                            route.title.contains("25 seats") -> onOpenRoom(25)
                            route.title.contains("30 seats") -> onOpenRoom(30)
                            route.tab != null -> onOpenTab(route.tab)
                            route.page != null -> onOpen(route.page)
                            else -> onMissing(route.title)
                        }
                    },
                    color = Panel,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(route.title, color = WhiteSilver, modifier = Modifier.weight(1f), fontSize = 13.sp)
                        Text(route.status, color = if (route.status == "Not implemented") RedDiamond else SoftSilver, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompleteProfilePreview(onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Not specified") }
    var country by remember { mutableStateOf("Pakistan") }
    var language by remember { mutableStateOf("Urdu") }
    var birthday by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InfoCard("Complete Profile · local preview only. Photo upload, age verification and Save are not connected.")
        Surface(Modifier.size(96.dp), color = Panel, shape = CircleShape, border = BorderStroke(2.dp, Purple)) {
            Box(contentAlignment = Alignment.Center) { Text("＋", color = Purple, fontSize = 28.sp) }
        }
        NovaInput("Name", name, { name = it }, singleLine = true)
        Text("Gender", color = SoftSilver)
        HorizontalChoices(listOf("Woman", "Man", "Other"), gender) { gender = it }
        Text("Country", color = SoftSilver)
        HorizontalChoices(listOf("Pakistan", "India", "Bangladesh", "Nepal", "Other"), country) { country = it }
        Text("Language", color = SoftSilver)
        HorizontalChoices(listOf("Urdu", "English", "Hindi", "Bangla", "Nepali"), language) { language = it }
        NovaInput("Birthday (18+ check not performed)", birthday, { birthday = it }, singleLine = true)
        PrimaryAction("Done · return to Home", onDone)
    }
}

@Composable
private fun PreviewSection(title: String, heading: String, detail: String) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(heading, color = WhiteSilver, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        InfoCard("$title · $detail")
        EmptyCard("No preview data", "This audit preview has no sample or fake records.")
    }
}

@Composable
private fun HomeScreen(onOpen: (NovaPage) -> Unit, previewAudit: Boolean) {
    var category by remember { mutableStateOf("Hot") }
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            NovaInput("Search rooms, users or ID", query, { query = it }, singleLine = true)
            Surface(Modifier.fillMaxWidth().height(140.dp), color = Panel, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.Center) {
                    Text("NOVA VOICE", color = WhiteSilver, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Owner announcements", color = SoftSilver, fontSize = 13.sp)
                }
            }
            Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(12.dp)) {
                Text("Announcements appear here when published by NOVA.", color = Purple, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
            }
            HorizontalChoices(listOf("Hot", "Popular", "Favorite", "Explore", "Events", "Game", "Family", "Friend"), category) {
                category = it
                when (it) {
                    "Popular" -> onOpen(NovaPage.POPULAR)
                    "Favorite" -> onOpen(NovaPage.FAVORITES)
                    "Explore" -> onOpen(NovaPage.EXPLORE)
                    "Events" -> onOpen(NovaPage.EVENTS)
                }
            }
            Text("Rooms", color = WhiteSilver, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            EmptyCard("No rooms available", "Rooms created by members will appear here.")
            Spacer(Modifier.height(64.dp))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.End) {
            Button(
                onClick = { onOpen(NovaPage.CREATE_ROOM) },
                modifier = Modifier.size(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Purple, contentColor = WhiteSilver),
                shape = CircleShape
            ) { Text("+", fontSize = 26.sp) }
        }
    }
}

@Composable
private fun CreateRoomScreen(previewAudit: Boolean, onOpenRoom: (Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Family") }
    var seatCount by remember { mutableStateOf("10") }
    var isPrivate by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EmptyCard("Room cover", "Choose a room photo after Storage is configured.")
        NovaInput("Room name", name, { name = it }, singleLine = true)
        NovaInput("Topic", topic, { topic = it }, singleLine = true)
        Text("Category", color = SoftSilver)
        HorizontalChoices(listOf("Hot", "Game", "Family", "Friend"), category) { category = it }
        Text("Seats", color = SoftSilver)
        HorizontalChoices(listOf("5", "10", "15", "20", "25", "30"), seatCount) { seatCount = it }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Private room", color = WhiteSilver, modifier = Modifier.weight(1f))
            Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
        }
        if (isPrivate) NovaInput("Room password", password, { password = it }, singleLine = true)
        InfoCard("Room publishing and permanent Room ID require a server. This preview does not create a room.")
        OutlinedButton(onClick = { onOpenRoom(seatCount.toIntOrNull() ?: 10) }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text(if (previewAudit) "Preview ${seatCount}-seat layout" else "Preview layout only", color = Purple)
        }
    }
}

@Composable
private fun VoiceRoomScreen(seatCount: Int, onOpenGifts: () -> Unit, onOpenSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InfoCard("PREVIEW LAYOUT · no live room, microphone, server ID, or participants.")
        Text("Room ID is assigned by the connected room service.", color = SoftSilver)
        Text("Owner", color = WhiteSilver, fontWeight = FontWeight.SemiBold)
        SeatCard("Owner seat")
        Text("Seats", color = WhiteSilver, fontWeight = FontWeight.SemiBold)
        (2..seatCount.coerceIn(5, 30)).toList().chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { SeatCard("Seat $it", Modifier.weight(1f)) }
            }
        }
        InfoCard("Members, room chat, speaking state and admin controls load from the room service.")
        OutlinedButton(onClick = onOpenGifts, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Gift catalog", color = Purple)
        }
        OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Room settings (not implemented)", color = Purple)
        }
    }
}

@Composable
private fun SeatCard(label: String, modifier: Modifier = Modifier) {
    Surface(modifier.height(92.dp), color = Panel, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Purple.copy(alpha = 0.5f))) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(Modifier.size(38.dp), color = Ink, shape = CircleShape, border = BorderStroke(1.dp, SoftSilver)) {}
            Text(label, color = SoftSilver, fontSize = 12.sp)
        }
    }
}

@Composable
private fun GiftPanelScreen() {
    var tab by remember { mutableStateOf("Gifts") }
    var category by remember { mutableStateOf("Hot") }
    var selected by remember { mutableStateOf<String?>(null) }
    val gifts = when (tab) {
        "Lucky" -> NovaEconomyConfig.luckyGifts
        "Relationship" -> listOf("CP Ring" to 0, "Homie" to 0, "Bestie" to 0)
        "Family" -> emptyList()
        else -> NovaEconomyConfig.gifts
    }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalChoices(listOf("Gifts", "Lucky", "Relationship", "Family"), tab) { tab = it; selected = null }
        if (tab == "Gifts") HorizontalChoices(listOf("Hot", "Recent", "Event", "Premium", "Custom"), category) { category = it }
        Text(
            if (tab == "Lucky") "Lucky gift · receiver ${NovaEconomyConfig.LUCKY_GIFT_RECEIVER_PERCENT}% · platform ${NovaEconomyConfig.LUCKY_GIFT_PLATFORM_PERCENT}% · sender ${NovaEconomyConfig.LUCKY_GIFT_SENDER_PERCENT}%"
            else "Receiver share: ${NovaEconomyConfig.NORMAL_GIFT_RECEIVER_PERCENT}% · platform: ${NovaEconomyConfig.NORMAL_GIFT_PLATFORM_PERCENT}%",
            color = SoftSilver,
            fontSize = 12.sp
        )
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(gifts.chunked(4)) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (name, price) ->
                        Surface(
                            Modifier.weight(1f).clickable { selected = name },
                            color = if (selected == name) Purple.copy(alpha = 0.2f) else Panel,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected == name) Purple else Panel)
                        ) {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("✦", color = if (tab == "Lucky") RedDiamond else SoftSilver, fontSize = 25.sp)
                                Text(name, color = WhiteSilver, fontSize = 12.sp, textAlign = TextAlign.Center)
                                Text(if (price == 0) "By relationship" else "$price Coin", color = SoftSilver, fontSize = 11.sp)
                            }
                            InfoCard("20,000 Coin gift example: normal → receiver 60,000 Diamond; lucky → receiver 50,000 Diamond + sender 2,000 Coin. Platform 40% split: Owner 16%, management 10%, server 8%, extra 6%.")
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        InfoCard("Sending gifts requires a verified Coin wallet. No balance is simulated and no gift can be sent in offline mode.")
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("Connect wallet to send", color = WhiteSilver)
        }
    }
}

@Composable
private fun MomentScreen(onOpen: (NovaPage) -> Unit) {
    var tab by remember { mutableStateOf("All") }
    Column(Modifier.fillMaxSize()) {
        HorizontalChoices(listOf("All", "My Moments", "Saved"), tab, Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) { tab = it }
        Column(Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            EmptyCard("No photo posts", "Published moments will appear here. Video posts are not supported.")
        }
        Button(onClick = { onOpen(NovaPage.NEW_MOMENT) }, modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("＋  Create photo post", color = WhiteSilver)
        }
    }
}

@Composable
private fun NewMomentScreen() {
    var caption by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("Everyone") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        EmptyCard("Select up to 3 photos", "Photo picker and upload will be enabled with Firebase Storage.")
        NovaInput("Caption", caption, { caption = it })
        Text("Audience", color = SoftSilver)
        HorizontalChoices(listOf("Everyone", "Friends", "Only me"), audience) { audience = it }
        InfoCard("Posts, editing, deletion, likes, comments, saves, sharing and gifts need the connected social service.")
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("Connect Storage and Moment service", color = WhiteSilver)
        }
    }
}

@Composable
private fun MessageScreen() {
    var tab by remember { mutableStateOf("Chats") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HorizontalChoices(listOf("Chats", "Room", "System", "Requests"), tab) { tab = it }
        if (tab == "System") InfoCard("Account and transaction notices will arrive here after notifications are enabled.")
        else if (tab == "Requests") InfoCard("Incoming friend requests will appear here.")
        else EmptyCard(if (tab == "Room") "No room conversations" else "No conversations", "Private calls and group chat are not included. One-to-one text and voice notes need messaging service setup.")
    }
}

@Composable
private fun MineScreen(userId: String, onOpen: (NovaPage) -> Unit, onLogout: () -> Unit, previewAudit: Boolean) {
    val id = if (previewAudit) "Preview only · no account" else "NOVA${userId.uppercase()}"
    val clipboard = LocalClipboardManager.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(Modifier.fillMaxWidth().clickable { onOpen(NovaPage.PROFILE) }, color = Panel, shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.size(64.dp), color = Ink, shape = CircleShape, border = BorderStroke(2.dp, Purple)) {}
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(if (previewAudit) "Local audit preview" else "NOVA member", color = WhiteSilver, fontWeight = FontWeight.SemiBold)
                    Text(id, color = SoftSilver, fontSize = 12.sp)
                    Text("Level —  ·  VIP —", color = Purple, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = { clipboard.setText(AnnotatedString(id)) }) {
                        Text("Copy ID", color = Purple, fontSize = 12.sp)
                    }
                    TextButton(onClick = { onOpen(NovaPage.PROFILE) }) {
                        Text("Edit", color = Purple, fontSize = 12.sp)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CountCard("Followers", onOpen, NovaPage.FOLLOWERS, Modifier.weight(1f))
            CountCard("Following", onOpen, NovaPage.FOLLOWING, Modifier.weight(1f))
            CountCard("Friends", onOpen, NovaPage.FRIENDS, Modifier.weight(1f))
        }
        Surface(Modifier.fillMaxWidth().clickable { onOpen(NovaPage.WALLET) }, color = Panel, shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Wallet", color = WhiteSilver, fontWeight = FontWeight.SemiBold)
                    Text("Coin —     Diamond —", color = SoftSilver, fontSize = 13.sp)
                }
                Text("Open  ›", color = Purple)
            }
        }
        Text("Your account", color = SoftSilver, fontSize = 13.sp)
        val entries = listOf(
            "Store" to NovaPage.STORE, "Backpack" to NovaPage.BACKPACK,
            "My room" to NovaPage.CREATE_ROOM, "Family" to NovaPage.FAMILY,
            "Tasks" to NovaPage.TASKS, "Saved posts" to NovaPage.MOMENTS,
            "Level" to NovaPage.LEVELS, "Rank" to NovaPage.RANKS,
            "VIP" to NovaPage.VIP, "Settings" to NovaPage.SETTINGS
        )
        entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (label, route) -> MenuCard(label, Modifier.weight(1f)) { onOpen(route) } }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            InfoCard("Role-based management panels appear only after a trusted server assigns a staff role.")
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(50.dp), border = BorderStroke(1.dp, RedDiamond)) {
            Text("Log out", color = RedDiamond)
        }
    }
}

@Composable
private fun CountCard(label: String, onOpen: (NovaPage) -> Unit, page: NovaPage, modifier: Modifier = Modifier) {
    Surface(modifier.clickable { onOpen(page) }, color = Panel, shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("—", color = WhiteSilver, fontWeight = FontWeight.Bold)
            Text(label, color = SoftSilver, fontSize = 11.sp)
        }
    }
}

@Composable
private fun WalletScreen(onOpen: (NovaPage) -> Unit) {
    var country by remember { mutableStateOf(NovaEconomyConfig.countries.first().country) }
    val selectedCountry = NovaEconomyConfig.countries.first { it.country == country }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Coin balance", color = SoftSilver)
                Text("—", color = WhiteSilver, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Diamond balance", color = SoftSilver)
                Text("—", color = RedDiamond, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
        InfoCard("Locked conversion: 200 Coin = 1,000 Diamond; 20,000 Coin = 100,000 Diamond = $1. Coin/Diamond do not expire. Balances are server-managed.")
        HorizontalChoices(NovaEconomyConfig.countries.map { it.country }, country) { country = it }
        InfoCard("${selectedCountry.country}: 1 USD = ${selectedCountry.localPerUsd} ${selectedCountry.currency}. Retail: ${selectedCountry.retailPriceFor20kCoin} ${selectedCountry.currency} for 20,000 Coin. Seller buy: ${selectedCountry.sellerPriceFor19kCoin} ${selectedCountry.currency} for 19,000 Coin.")
        InfoCard("Host first target: 120,000 Diamond = $1.20 = ${selectedCountry.firstTargetSalary}. Withdrawal threshold: 500,000 Diamond = $5 = ${selectedCountry.withdrawalSalary}.")
        PrimaryAction("Buy Coin / Recharge") { onOpen(NovaPage.RECHARGE) }
        SecondaryAction("Withdraw Diamond") { onOpen(NovaPage.WITHDRAW) }
        SecondaryAction("Transaction history") { onOpen(NovaPage.HISTORY) }
        InfoCard("No bank transfers. Withdrawal minimum: ${NovaEconomyConfig.MINIMUM_WITHDRAWAL_DIAMONDS} Diamond. Coin and Diamond do not expire.")
    }
}

@Composable
private fun RechargeScreen() {
    var region by remember { mutableStateOf(NovaEconomyConfig.countries.first().country) }
    var reference by remember { mutableStateOf("") }
    val country = NovaEconomyConfig.countries.first { it.country == region }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Select region", color = SoftSilver)
        HorizontalChoices(NovaEconomyConfig.countries.map { it.country }, region) { region = it }
        Text("Payment methods", color = WhiteSilver, fontWeight = FontWeight.SemiBold)
        InfoCard("${country.paymentMethods.joinToString(" · ")}. Bank payments are not supported.")
        InfoCard("Retail package: ${country.retailPriceFor20kCoin} ${country.currency} → 20,000 Coin → 100,000 Diamond.")
        InfoCard("Coin Seller company price: ${country.sellerPriceFor19kCoin} ${country.currency} → 19,000 Coin for $1 USD.")
        InfoCard("First target ${NovaEconomyConfig.FIRST_HOST_TARGET_DIAMONDS} Diamond → ${country.firstTargetSalary}; withdrawal ${NovaEconomyConfig.MINIMUM_WITHDRAWAL_DIAMONDS} Diamond → ${country.withdrawalSalary}.")
        NovaInput("Payment reference", reference, { reference = it }, singleLine = true)
        EmptyCard("Payment screenshot", "Secure upload is unavailable until Firebase Storage is configured.")
        InfoCard("A screenshot must be verified only once. The server must reject duplicate screenshots and credit Coin exactly once.")
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("Connect payment verification", color = WhiteSilver)
        }
    }
}

@Composable
private fun WithdrawalScreen() {
    var amount by remember { mutableStateOf("") }
    var accountName by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard("Minimum withdrawal: ${NovaEconomyConfig.MINIMUM_WITHDRAWAL_DIAMONDS} Diamond. 15-day host period; target requires ${NovaEconomyConfig.HOST_MINIMUM_LIVE_DAYS} live days and ${NovaEconomyConfig.HOST_MINIMUM_LIVE_HOURS} total live hours. Payment is through supported local wallets only; no bank transfer.")
        NovaInput("Amount in Diamond", amount, { amount = it }, singleLine = true)
        NovaInput("Account holder name", accountName, { accountName = it }, singleLine = true)
        NovaInput("Wallet account / mobile number", accountNumber, { accountNumber = it }, singleLine = true)
        Text("Status is server managed: Pending · Processing · Paid · Verified · Rejected", color = SoftSilver, fontSize = 12.sp)
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("Connect Accounts verification", color = WhiteSilver)
        }
    }
}

@Composable
private fun StoreScreen() {
    var category by remember { mutableStateOf("Frame") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalChoices(listOf("Frame", "Entry", "Bubble", "VIP Tag"), category) { category = it }
        EmptyCard("No store items loaded", "The store catalog, prices, duration, preview and purchases must be supplied by the owner service.")
        InfoCard("Purchases remain disabled until server-side wallet transactions prevent duplicate charges.")
    }
}

@Composable
private fun RankScreen() {
    var period by remember { mutableStateOf("Daily") }
    var type by remember { mutableStateOf("Sending") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalChoices(listOf("Daily", "Weekly", "Monthly"), period) { period = it }
        HorizontalChoices(listOf("Sending", "Receiving"), type) { type = it }
        EmptyCard("No rankings", "Rankings are empty until verified activity is available.")
    }
}

@Composable
private fun EditProfileScreen(userId: String) {
    var name by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val permanentId = "NOVA${userId.uppercase()}"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EmptyCard("Profile photo", "Photo upload requires Firebase Storage.")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(permanentId, color = WhiteSilver, modifier = Modifier.weight(1f))
            TextButton(onClick = { clipboard.setText(AnnotatedString(permanentId)) }) {
                Text("Copy ID", color = Purple)
            }
        }
        NovaInput("Name", name, { name = it }, singleLine = true)
        NovaInput("Bio", bio, { bio = it })
        NovaInput("Country", country, { country = it }, singleLine = true)
        InfoCard("Profile changes are not persisted until Firestore profile updates are enabled.")
        Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
            Text("Connect profile service to save", color = WhiteSilver)
        }
    }
}

@Composable
private fun SettingsScreen(onOpen: (NovaPage) -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MenuCard("Notifications", Modifier.fillMaxWidth()) { onOpen(NovaPage.NOTIFICATIONS) }
        MenuCard("Privacy", Modifier.fillMaxWidth()) { onOpen(NovaPage.PRIVACY) }
        MenuCard("Blocked users", Modifier.fillMaxWidth()) { onOpen(NovaPage.BLOCKED) }
        MenuCard("Language", Modifier.fillMaxWidth()) { onOpen(NovaPage.LANGUAGE) }
        MenuCard("About, Privacy and Terms", Modifier.fillMaxWidth()) { onOpen(NovaPage.ABOUT) }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Log out", color = RedDiamond) }
    }
}

@Composable
private fun NotificationSettingsScreen() {
    val labels = listOf("Messages", "Moment likes", "Comments", "Gifts", "VIP expiry", "Recharge verification", "Withdrawal status", "Family invitations")
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        labels.forEach { label ->
            var enabled by remember { mutableStateOf(true) }
            Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = WhiteSilver, modifier = Modifier.weight(1f))
                Switch(checked = enabled, onCheckedChange = { enabled = it })
            }
        }
        InfoCard("These preferences are currently on this device only; sync them after FCM and account settings are configured.")
    }
}

@Composable
private fun LanguageScreen() {
    var selected by remember { mutableStateOf("English") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("English", "اردو", "हिन्दी", "বাংলা", "नेपाली").forEach { language ->
            MenuCard("$language${if (selected == language) "  ✓" else ""}", Modifier.fillMaxWidth()) { selected = language }
        }
        InfoCard("Language choice is local until account preference sync is connected.")
    }
}

@Composable
private fun RolesScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        InfoCard("Management hierarchy preview only. Roles and authority must come from verified server claims; the client cannot grant roles.")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(NovaManagementConfig.roles) { role ->
                Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(role, color = WhiteSilver, modifier = Modifier.weight(1f))
                        Text(
                            NovaManagementConfig.parentByRole[role]?.let { "Reports to $it" } ?: "Top role",
                            color = SoftSilver,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchScreen() {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NovaInput("Search rooms, users or permanent ID", query, { query = it }, singleLine = true)
        EmptyCard("Search", "Live results are available after Firestore indexes and account privacy rules are configured.")
    }
}

@Composable
private fun SimpleFeatureScreen(title: String, description: String, items: List<String> = emptyList()) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = WhiteSilver, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(description, color = SoftSilver, fontSize = 14.sp)
        items.forEach { item -> InfoCard(item) }
    }
}

@Composable
private fun HorizontalChoices(
    choices: List<String>,
    selected: String,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        choices.forEach { choice ->
            FilterChip(
                selected = choice == selected,
                onClick = { onSelect(choice) },
                label = { Text(choice, fontSize = 11.sp) }
            )
        }
    }
}

@Composable
private fun MenuCard(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = Panel,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(label, color = WhiteSilver, modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp), fontSize = 14.sp)
    }
}

@Composable
private fun EmptyCard(title: String, detail: String) {
    Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, color = WhiteSilver, fontWeight = FontWeight.SemiBold)
            Text(detail, color = SoftSilver, fontSize = 13.sp)
        }
    }
}

@Composable
private fun InfoCard(text: String) {
    Surface(Modifier.fillMaxWidth(), color = Panel, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Purple.copy(alpha = 0.35f))) {
        Text(text, color = SoftSilver, modifier = Modifier.padding(14.dp), fontSize = 13.sp)
    }
}

@Composable
private fun NovaInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, color = SoftSilver) },
        singleLine = singleLine,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun PrimaryAction(text: String, onClick: () -> Unit) {
    Button(onClick, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
        Text(text, color = WhiteSilver)
    }
}

@Composable
private fun SecondaryAction(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick, modifier = Modifier.fillMaxWidth().height(50.dp), border = BorderStroke(1.dp, Purple)) {
        Text(text, color = Purple)
    }
}

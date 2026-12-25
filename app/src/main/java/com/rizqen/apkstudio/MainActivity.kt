package com.rizqen.apkstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Brand = Color(0xFF5146E5)
private val BrandDark = Color(0xFF3930B8)
private val Accent = Color(0xFF13A89E)
private val Page = Color(0xFFF5F6FB)
private val Ink = Color(0xFF20243A)
private val Muted = Color(0xFF777E95)

private enum class MainTab(val label: String) {
    Home("Home"), Discover("Discover"), Market("Market"), Messages("Messages"), Profile("Profile")
}

private data class BusinessPost(
    val initials: String,
    val business: String,
    val category: String,
    val location: String,
    val time: String,
    val message: String,
    val tags: String,
    val likes: Int,
    val comments: Int
)

private val samplePosts = listOf(
    BusinessPost("AK", "Akinola Foods & Supplies", "Food & Agriculture", "Lagos, Nigeria", "24 min ago",
        "We supply quality grains, cooking oil and food ingredients to retailers and restaurants. Wholesale enquiries are welcome.",
        "#Wholesale #FoodSupply #MadeInNigeria", 128, 24),
    BusinessPost("NM", "Northstar Fashion House", "Fashion & Clothing", "Kano, Nigeria", "1 hr ago",
        "New collection now available. We are looking for reliable retailers and distribution partners across Nigeria.",
        "#Fashion #Retailers #Partnership", 86, 17),
    BusinessPost("TC", "TechCraft Solutions", "Technology", "Abuja, FCT", "3 hrs ago",
        "Helping small businesses get online with practical digital tools. Connect with us to discuss collaboration.",
        "#Technology #SmallBusiness #Nigeria", 64, 9)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RIZQENConnectApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RIZQENConnectApp() {
    var selectedTab by remember { mutableStateOf(MainTab.Home) }
    var darkMode by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var likedPosts by remember { mutableStateOf(setOf<String>()) }

    val colors = if (darkMode) darkColorScheme(
        primary = Color(0xFF9B94FF), secondary = Color(0xFF5BD4C8),
        background = Color(0xFF10121C), surface = Color(0xFF1B1E2B),
        onBackground = Color(0xFFF4F4FA), onSurface = Color(0xFFF4F4FA)
    ) else lightColorScheme(
        primary = Brand, secondary = Accent, background = Page,
        surface = Color.White, onBackground = Ink, onSurface = Ink
    )

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text("RIZQEN", color = Brand, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.5.sp)
                            Text("CONNECT", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { searchText = "" }) { Icon(Icons.Default.Search, "Search") }
                        IconButton(onClick = { darkMode = !darkMode }) {
                            Icon(if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle theme")
                        }
                        IconButton(onClick = { selectedTab = MainTab.Messages }) {
                            Icon(Icons.Default.NotificationsNone, "Notifications")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    MainTab.values().forEach { tab ->
                        val icon = when (tab) {
                            MainTab.Home -> Icons.Default.Home
                            MainTab.Discover -> Icons.Default.Explore
                            MainTab.Market -> Icons.Default.Storefront
                            MainTab.Messages -> Icons.Default.ChatBubbleOutline
                            MainTab.Profile -> Icons.Default.Person
                        }
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                MainTab.Home -> HomeScreen(
                    modifier = Modifier.padding(padding),
                    likedPosts = likedPosts,
                    onLike = { name -> likedPosts = if (name in likedPosts) likedPosts - name else likedPosts + name },
                    onDiscover = { selectedTab = MainTab.Discover }
                )
                MainTab.Discover -> DiscoverScreen(Modifier.padding(padding), searchText, { searchText = it })
                MainTab.Market -> MarketScreen(Modifier.padding(padding))
                MainTab.Messages -> MessagesScreen(Modifier.padding(padding))
                MainTab.Profile -> ProfileScreen(Modifier.padding(padding), darkMode, { darkMode = it })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(modifier: Modifier, likedPosts: Set<String>, onLike: (String) -> Unit, onDiscover: () -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Brand)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("BUSINESS CONNECTIONS START HERE", color = Color(0xFFDCD9FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("Meet people.\\nBuild business.", color = Color.White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Discover businesses, share what you do and find opportunities across Nigeria.", color = Color.White.copy(alpha = .88f), fontSize = 13.sp)
                    FilledTonalButton(onClick = onDiscover, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White, contentColor = Brand)) {
                        Text("Explore businesses")
                        Icon(Icons.Default.ArrowForward, null, Modifier.padding(start = 6.dp))
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Your business community", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Updates from across Nigeria", color = Muted, fontSize = 12.sp)
                }
                TextButton(onClick = onDiscover) { Text("Discover") }
            }
        }
        items(samplePosts) { post ->
            PostCard(post, post.business in likedPosts, { onLike(post.business) })
        }
        item {
            Text("You're viewing sample content. Create an account and connect a live service before real posts and messages are available.",
                color = Muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
private fun PostCard(post: BusinessPost, liked: Boolean, onLike: () -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(post.initials, Brand)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(post.business, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${post.category} · ${post.location}", color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(post.time, color = Muted, fontSize = 10.sp)
            }
            Text(post.message, fontSize = 13.sp, lineHeight = 19.sp)
            Text(post.tags, color = Brand, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .5f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onLike) {
                    Icon(if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (liked) Color(0xFFE65A76) else Muted)
                    Text(if (liked) "Liked" else "Like", modifier = Modifier.padding(start = 5.dp))
                }
                TextButton(onClick = {}) {
                    Icon(Icons.Default.ChatBubbleOutline, null)
                    Text("${post.comments} comments", modifier = Modifier.padding(start = 5.dp))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {}) { Icon(Icons.Default.Share, "Share") }
            }
        }
    }
}

@Composable
private fun DiscoverScreen(modifier: Modifier, query: String, onQuery: (String) -> Unit) {
    val businesses = listOf(
        Triple("Akinola Foods & Supplies", "Food supplier · Lagos", "AK"),
        Triple("Northstar Fashion House", "Fashion · Kano", "NM"),
        Triple("TechCraft Solutions", "Technology · Abuja", "TC"),
        Triple("GreenFields Agro Ventures", "Agriculture · Kaduna", "GF"),
        Triple("Coastal Logistics", "Transport · Port Harcourt", "CL")
    )
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Discover businesses", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Find people, suppliers and businesses across Nigeria.", color = Muted, fontSize = 13.sp)
        OutlinedTextField(value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search business or category") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(16.dp), singleLine = true)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(businesses.filter { query.isBlank() || it.first.contains(query, true) || it.second.contains(query, true) }) { item ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        InitialAvatar(item.third, Accent)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(item.first, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(item.second, color = Muted, fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = {}, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("View") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Business marketplace", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Discover products and services offered by businesses.", color = Muted, fontSize = 13.sp)
        OutlinedTextField(value = "", onValueChange = {}, modifier = Modifier.fillMaxWidth(), enabled = false, placeholder = { Text("Search products and services — coming soon") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(16.dp))
        FeatureNotice(Icons.Default.Storefront, "Product listings", "Businesses will be able to publish products, prices, photos and service details.")
        FeatureNotice(Icons.Default.LocalShipping, "Supplier connections", "Buyers will be able to contact suppliers and request quotations.")
        FeatureNotice(Icons.Default.ShoppingBag, "Orders and transactions", "Secure ordering and payment integrations will be added after the marketplace foundation.")
    }
}

@Composable
private fun MessagesScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Messages", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Your business conversations in one place.", color = Muted, fontSize = 13.sp)
        FeatureNotice(Icons.Default.Forum, "Private conversations", "Real-time one-to-one messaging will connect members across different phones.")
        FeatureNotice(Icons.Default.Groups, "Business groups", "Create communities for industries, locations and professional interests.")
        FeatureNotice(Icons.Default.Call, "Voice and video calls", "Calling will be introduced after secure messaging is working.")
    }
}

@Composable
private fun ProfileScreen(modifier: Modifier, darkMode: Boolean, onDarkMode: (Boolean) -> Unit) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Your profile", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InitialAvatar("RC", Brand, 64)
                Text("Your name", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Personal profile · Business profile setup coming soon", color = Muted, fontSize = 12.sp)
                Button(onClick = {}, enabled = false) { Text("Create business profile") }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DarkMode, null, tint = Brand)
                Text("Dark appearance", Modifier.weight(1f).padding(start = 12.dp), fontWeight = FontWeight.Medium)
                Switch(checked = darkMode, onCheckedChange = onDarkMode)
            }
        }
        FeatureNotice(Icons.Default.VerifiedUser, "Privacy and security", "Account controls, verification and privacy settings will be added with registration.")
    }
}

@Composable
private fun FeatureNotice(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Brand.copy(alpha = .10f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Brand)
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun InitialAvatar(initials: String, color: Color, size: Int = 46) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(color.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
        Text(initials, color = color, fontWeight = FontWeight.Bold, fontSize = (size / 3).sp)
    }
}

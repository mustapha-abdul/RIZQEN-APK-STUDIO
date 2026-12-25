package com.rizqen.apkstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090F1E)
private val Glass = Color(0xFF18253B)
private val Blue = Color(0xFF8795FF)
private val Mint = Color(0xFF61DCC8)
private val Muted = Color(0xFF9AA9C2)
private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Default.Home), Explore("Explore", Icons.Default.Explore),
    Market("Market", Icons.Default.Storefront), Inbox("Inbox", Icons.Default.ChatBubbleOutline),
    Profile("Profile", Icons.Default.PersonOutline)
}
private data class Post(val initials:String,val name:String,val category:String,val city:String,val age:String,val body:String,val tags:String,val likes:Int,val comments:Int,val tint:Color)
private val posts = listOf(
    Post("AF","Akinola Foods & Supplies","Food & Agriculture","Lagos","24 min","We supply quality grains, cooking oil and food ingredients to retailers and restaurants. Wholesale enquiries are welcome.","#Wholesale   #FoodSupply",128,24,Mint),
    Post("NF","Northstar Fashion House","Fashion & Clothing","Kano","1 hr","Our latest collection is ready. We are looking for reliable retailers and distribution partners across Nigeria.","#Fashion   #Partnership",86,17,Blue),
    Post("TC","TechCraft Solutions","Technology","Abuja","3 hrs","Helping small businesses get online with practical digital tools. Connect with us to discuss collaboration.","#Technology   #SmallBusiness",64,9,Color(0xFFFFB86B))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { ConnectApp() } }
}

@Composable private fun ConnectApp() {
    var tab by remember { mutableStateOf(Tab.Home) }
    var dark by remember { mutableStateOf(true) }
    var search by remember { mutableStateOf("") }
    var liked by remember { mutableStateOf(setOf<String>()) }
    val scheme = if (dark) darkColorScheme(primary=Blue,secondary=Mint,background=Night,surface=Color(0xFF111D31),onBackground=Color(0xFFF3F6FF),onSurface=Color(0xFFF3F6FF),outline=Color(0xFF34445F))
        else lightColorScheme(primary=Color(0xFF4D60DB),secondary=Color(0xFF168F89),background=Color(0xFFF0F3FA),surface=Color.White,onBackground=Color(0xFF19243A),onSurface=Color(0xFF19243A))
    MaterialTheme(colorScheme=scheme) {
        Box(Modifier.fillMaxSize().background(if(dark) Brush.verticalGradient(listOf(Color(0xFF14233D),Night,Color(0xFF080D18))) else Brush.verticalGradient(listOf(Color(0xFFE6ECFA),Color(0xFFF5F7FB),Color.White)))) {
            Scaffold(containerColor=Color.Transparent,
                topBar={
                    Row(Modifier.fillMaxWidth().padding(start=19.dp,end=15.dp,top=13.dp,bottom=10.dp),verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Blue,Color(0xFF4053C8)))),contentAlignment=Alignment.Center){ Text("R",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Black) }
                        Column(Modifier.weight(1f).padding(start=11.dp)){ Text("RIZQEN",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=2.5.sp); Text("CONNECT",fontSize=18.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.3.sp) }
                        TopIcon(Icons.Default.Search){tab=Tab.Explore;search=""}
                        TopIcon(Icons.Default.NotificationsNone){tab=Tab.Inbox}
                        TopIcon(if(dark) Icons.Default.LightMode else Icons.Default.DarkMode){dark=!dark}
                    }
                },
                bottomBar={
                    Row(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=9.dp).shadow(18.dp,RoundedCornerShape(25.dp)).clip(RoundedCornerShape(25.dp)).background(if(dark) Color(0xE91B2940) else Color(0xF2FFFFFF)).padding(5.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                        Tab.values().forEach { item ->
                            val active=tab==item
                            Column(Modifier.weight(1f).clip(RoundedCornerShape(17.dp)).background(if(active) Blue.copy(alpha=.18f) else Color.Transparent).clickable{tab=item}.padding(vertical=9.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                                Icon(item.icon,null,tint=if(active) Blue else Muted,modifier=Modifier.size(20.dp))
                                Text(item.label,fontSize=10.sp,fontWeight=if(active) FontWeight.Bold else FontWeight.Medium,color=if(active) Blue else Muted)
                            }
                        }
                    }
                }
            ){ pad ->
                when(tab){
                    Tab.Home -> Home(Modifier.padding(pad),liked,{ n->liked=if(n in liked) liked-n else liked+n },{tab=Tab.Explore})
                    Tab.Explore -> Explore(Modifier.padding(pad),search,{search=it})
                    Tab.Market -> Market(Modifier.padding(pad))
                    Tab.Inbox -> Inbox(Modifier.padding(pad))
                    Tab.Profile -> Profile(Modifier.padding(pad),dark,{dark=it})
                }
            }
        }
    }
}
@Composable private fun TopIcon(icon:ImageVector,onClick:()->Unit){ Box(Modifier.padding(start=7.dp).size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha=.78f)).clickable(onClick=onClick),contentAlignment=Alignment.Center){Icon(icon,null,modifier=Modifier.size(19.dp))} }
@Composable private fun GlassCard(content:@Composable ColumnScope.()->Unit){ Column(Modifier.fillMaxWidth().shadow(12.dp,RoundedCornerShape(23.dp)).clip(RoundedCornerShape(23.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha=.80f)).padding(16.dp),content=content) }
@Composable private fun Home(modifier:Modifier,liked:Set<String>,onLike:(String)->Unit,onExplore:()->Unit){
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(start=16.dp,end=16.dp,top=8.dp,bottom=22.dp),verticalArrangement=Arrangement.spacedBy(15.dp)){
        item{
            Box(Modifier.fillMaxWidth().shadow(18.dp,RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF6375F0),Color(0xFF344B9B),Color(0xFF173D50))))){
                Column(Modifier.padding(21.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                    Row(verticalAlignment=Alignment.CenterVertically){ Text("NIGERIA BUSINESS NETWORK",color=Color.White.copy(alpha=.85f),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp); Spacer(Modifier.weight(1f)); Icon(Icons.Default.AutoAwesome,null,tint=Mint) }
                    Text("Where business\nfinds its people.",color=Color.White,fontSize=29.sp,lineHeight=34.sp,fontWeight=FontWeight.Bold)
                    Text("Discover opportunities. Build trusted connections. Grow beyond borders.",color=Color.White.copy(alpha=.83f),fontSize=13.sp,lineHeight=19.sp)
                    Row(verticalAlignment=Alignment.CenterVertically){ Button(onClick=onExplore,colors=ButtonDefaults.buttonColors(containerColor=Color.White,contentColor=Color(0xFF394DB9)),shape=RoundedCornerShape(14.dp)){Text("Explore network",fontWeight=FontWeight.Bold);Icon(Icons.Default.ArrowForward,null,Modifier.padding(start=6.dp).size(16.dp))}; Spacer(Modifier.width(10.dp)); Text("36 STATES + FCT",color=Color.White.copy(alpha=.8f),fontSize=9.sp,fontWeight=FontWeight.Bold) }
                }
            }
        }
        item{ Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){ Metric("Businesses","Discover",Icons.Default.Business,Modifier.weight(1f));Metric("Opportunities","Connect",Icons.Default.Handshake,Modifier.weight(1f));Metric("Marketplace","Explore",Icons.Default.Storefront,Modifier.weight(1f)) } }
        item{ Column { Text("Business pulse",fontSize=20.sp,fontWeight=FontWeight.Bold);Text("Ideas, updates and opportunities",color=Muted,fontSize=12.sp) } }
        items(posts){ p-> PostCard(p,p.name in liked){onLike(p.name)} }
        item{Text("Preview content · Live community features are still being built.",color=Muted,fontSize=11.sp)}
    }
}
@Composable private fun Metric(title:String,sub:String,icon:ImageVector,modifier:Modifier){Column(modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surface.copy(alpha=.78f)).padding(11.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){Icon(icon,null,tint=Mint,modifier=Modifier.size(19.dp));Text(title,fontSize=11.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis);Text(sub,color=Muted,fontSize=10.sp)}}
@Composable private fun PostCard(p:Post,liked:Boolean,onLike:()->Unit){
    GlassCard{
        Row(verticalAlignment=Alignment.CenterVertically){ Avatar(p.initials,p.tint);Column(Modifier.weight(1f).padding(start=10.dp)){Text(p.name,fontSize=13.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis);Text(p.category+" · "+p.city,color=Muted,fontSize=10.sp)};Text(p.age,color=Muted,fontSize=10.sp) }
        Spacer(Modifier.height(12.dp));Text(p.body,fontSize=13.sp,lineHeight=20.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.92f))
        Spacer(Modifier.height(11.dp));Text(p.tags,color=Blue,fontSize=11.sp,fontWeight=FontWeight.SemiBold);Spacer(Modifier.height(10.dp));HorizontalDivider(color=MaterialTheme.colorScheme.outline.copy(alpha=.35f))
        Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick=onLike){Icon(if(liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,null,tint=if(liked) Color(0xFFFF718D) else Muted);Text(if(liked)"Liked" else "Like",color=Muted,fontSize=11.sp)};TextButton(onClick={}){Icon(Icons.Default.ChatBubbleOutline,null,tint=Muted);Text(p.comments.toString(),color=Muted,fontSize=11.sp)};Spacer(Modifier.weight(1f));IconButton(onClick={}){Icon(Icons.Default.Share,null,tint=Muted)}}
    }
}
@Composable private fun Explore(modifier:Modifier,query:String,onQuery:(String)->Unit){
    val businesses=listOf(Triple("Akinola Foods & Supplies","Food supplier · Lagos","AF"),Triple("Northstar Fashion House","Fashion · Kano","NF"),Triple("TechCraft Solutions","Technology · Abuja","TC"),Triple("GreenFields Agro Ventures","Agriculture · Kaduna","GF"),Triple("Coastal Logistics","Transport · Port Harcourt","CL"))
    Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
        Heading("Discover","Find the people and businesses moving Nigeria forward.")
        OutlinedTextField(query,onQuery,Modifier.fillMaxWidth(),placeholder={Text("Search name, industry or location")},leadingIcon={Icon(Icons.Default.Search,null)},shape=RoundedCornerShape(17.dp),singleLine=true)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("All","Suppliers","Services","Investors").forEachIndexed{i,s->Box(Modifier.clip(CircleShape).background(if(i==0) Blue.copy(alpha=.2f) else MaterialTheme.colorScheme.surface.copy(alpha=.8f)).padding(horizontal=13.dp,vertical=8.dp)){Text(s,color=if(i==0) Blue else Muted,fontSize=10.sp,fontWeight=FontWeight.SemiBold)}}}
        LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){items(businesses.filter{query.isBlank()||it.first.contains(query,true)||it.second.contains(query,true)}){b->GlassCard{Row(verticalAlignment=Alignment.CenterVertically){Avatar(b.third,Mint,48);Column(Modifier.weight(1f).padding(start=12.dp)){Text(b.first,fontSize=13.sp,fontWeight=FontWeight.Bold);Text(b.second,color=Muted,fontSize=11.sp);Text("Business preview",color=Mint,fontSize=10.sp)};Icon(Icons.Default.ChevronRight,null,tint=Muted)}}}}
    }
}
@Composable private fun Market(modifier:Modifier){Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Heading("Marketplace","Discover products, services and suppliers.")
    GlassCard{Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Search,null,tint=Muted);Text("Search products and services",color=Muted,modifier=Modifier.padding(start=10.dp),fontSize=13.sp)}}
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(Brush.linearGradient(listOf(Color(0xFF1C5962),Color(0xFF1B3452)))).padding(20.dp)){Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("BUY. SELL. CONNECT.",color=Mint,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp);Text("Business starts with the right connection.",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold);Text("Product listings and supplier enquiries are planned for the next build phase.",color=Color.White.copy(alpha=.75f),fontSize=12.sp)}}
    Feature(Icons.Default.Inventory2,"Products & services","Explore business listings and offerings.");Feature(Icons.Default.LocalShipping,"Supplier network","Find wholesalers, distributors and partners.");Feature(Icons.Default.RequestQuote,"Request a quote","Start a conversation about business needs.")
}}
@Composable private fun Inbox(modifier:Modifier){Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Heading("Your inbox","Keep business conversations in one place.")
    GlassCard{Column(Modifier.fillMaxWidth().padding(vertical=22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp)){Box(Modifier.size(64.dp).clip(CircleShape).background(Blue.copy(alpha=.16f)),contentAlignment=Alignment.Center){Icon(Icons.Default.Forum,null,tint=Blue,modifier=Modifier.size(29.dp))};Text("Conversations are coming",fontSize=16.sp,fontWeight=FontWeight.Bold);Text("Private messaging and business groups will connect members after account and server services are ready.",color=Muted,fontSize=12.sp,lineHeight=18.sp)}}
    Feature(Icons.Default.Groups,"Business communities","Connect with people in your industry.");Feature(Icons.Default.AttachFile,"Files and voice notes","Keep important business details together.")
}}
@Composable private fun Profile(modifier:Modifier,dark:Boolean,onDark:(Boolean)->Unit){Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){Heading("Profile","Your identity across the RIZQEN network.")
    GlassCard{Column(Modifier.fillMaxWidth().padding(vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(9.dp)){Avatar("RC",Blue,76);Text("Your profile",fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Personal account · Setup preview",color=Muted,fontSize=11.sp);OutlinedButton(onClick={},shape=RoundedCornerShape(14.dp)){Text("Business profile setup")}}}
    GlassCard{Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.DarkMode,null,tint=Blue);Column(Modifier.weight(1f).padding(start=12.dp)){Text("Appearance",fontWeight=FontWeight.SemiBold,fontSize=13.sp);Text("Choose your preferred theme",color=Muted,fontSize=10.sp)};Switch(checked=dark,onCheckedChange=onDark)}}
    Feature(Icons.Default.Security,"Privacy & security","Account and safety controls.");Feature(Icons.Default.VerifiedUser,"Business verification","Build trust with transparent verification.")
}}
@Composable private fun Heading(title:String,subtitle:String){Column(verticalArrangement=Arrangement.spacedBy(5.dp)){Text(title,fontSize=25.sp,fontWeight=FontWeight.Bold);Text(subtitle,color=Muted,fontSize=12.sp,lineHeight=17.sp)}}
@Composable private fun Feature(icon:ImageVector,title:String,description:String){GlassCard{Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(Blue.copy(alpha=.15f)),contentAlignment=Alignment.Center){Icon(icon,null,tint=Blue)};Column(Modifier.weight(1f).padding(start=12.dp)){Text(title,fontSize=13.sp,fontWeight=FontWeight.Bold);Text(description,color=Muted,fontSize=11.sp)};Icon(Icons.Default.ChevronRight,null,tint=Muted)}}}
@Composable private fun Avatar(initials:String,tint:Color,size:Int=46){Box(Modifier.size(size.dp).clip(CircleShape).background(Brush.linearGradient(listOf(tint.copy(alpha=.38f),tint.copy(alpha=.12f)))),contentAlignment=Alignment.Center){Text(initials,color=Color.White,fontWeight=FontWeight.Bold,fontSize=(size/3).sp)}}

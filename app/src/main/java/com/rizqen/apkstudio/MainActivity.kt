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

private val Ink=Color(0xFF14181F)
private val Muted=Color(0xFF64748B)
private val Sky=Color(0xFF0EA5E9)
private val Mint=Color(0xFF10B981)
private val Canvas=Color(0xFFF6F7F9)
private enum class Tab(val label:String,val icon:ImageVector){
    Hub("Hub",Icons.Default.Dashboard),Feed("Feed",Icons.Default.DynamicFeed),
    Market("Market",Icons.Default.Storefront),Opportunities("Opportunities",Icons.Default.WorkOutline),
    Messages("Messages",Icons.Default.ChatBubbleOutline)
}
private data class Post(val initials:String,val name:String,val category:String,val city:String,val time:String,val body:String,val likes:Int,val comments:Int,val tint:Color)
private val posts=listOf(
    Post("AF","Akinola Foods & Supplies","Food & Agriculture","Lagos","24 min ago","We supply quality grains, cooking oil and food ingredients to retailers and restaurants. Wholesale enquiries are welcome.",128,24,Mint),
    Post("NF","Northstar Fashion House","Fashion & Clothing","Kano","1 hr ago","Our latest collection is ready. We are looking for reliable retailers and distribution partners across Nigeria.",86,17,Sky),
    Post("TC","TechCraft Solutions","Technology","FCT Abuja","3 hrs ago","Helping small businesses get online with practical digital tools. Connect with us to discuss collaboration.",64,9,Color(0xFFF59E0B))
)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{ConnectTemplate()}}}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ConnectTemplate(){
    var tab by remember{mutableStateOf(Tab.Hub)}
    var dark by remember{mutableStateOf(false)}
    var settings by remember{mutableStateOf(false)}
    var dialog by remember{mutableStateOf("")}
    var name by remember{mutableStateOf("Mustapha Abdulhakeem")}
    var biz by remember{mutableStateOf("Rizqen Connect Hub")}
    var search by remember{mutableStateOf("")}
    var postText by remember{mutableStateOf("")}
    var listing by remember{mutableStateOf("")}
    var liked by remember{mutableStateOf(setOf<String>())}
    val bg=if(dark)Color(0xFF101820) else Canvas
    val surface=if(dark)Color(0xFF1C2933) else Color.White
    val ink=if(dark)Color(0xFFF1F5F9) else Ink
    val muted=if(dark)Color(0xFF9AAAB7) else Muted
    val outline=if(dark)Color(0xFF34434D) else Color(0xFFE8EDF1)
    val scheme=if(dark)darkColorScheme(primary=Color(0xFF38BDF8),secondary=Color(0xFF34D399),background=bg,surface=surface,onSurface=ink,onBackground=ink,outline=outline) else lightColorScheme(primary=Sky,secondary=Mint,background=bg,surface=surface,onSurface=ink,onBackground=ink,outline=outline)
    MaterialTheme(colorScheme=scheme){
        Scaffold(containerColor=bg,topBar={
            Column(Modifier.background(bg)){
                Row(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Color(0xFFB9DDE9),Color(0xFFE6F3F7)))),contentAlignment=Alignment.Center){Text("R",fontSize=25.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF17617D))}
                    Column(Modifier.weight(1f).padding(start=11.dp)){Text("RIZQEN CONNECT",fontSize=17.sp,fontWeight=FontWeight.ExtraBold,color=ink);Text("Nigeria's Business Network",fontSize=11.sp,color=muted)}
                    TopButton(Icons.Default.NotificationsNone){dialog="notifications"}
                    TopButton(Icons.Default.Settings){settings=true}
                }
                Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=3.dp)){Text("36 STATES + FCT",fontSize=10.sp,fontWeight=FontWeight.Bold,color=muted,letterSpacing=1.sp);Spacer(Modifier.weight(1f));Text("Interactive Preview",fontSize=10.sp,color=muted)}
            }
        },bottomBar={
            NavigationBar(containerColor=surface,tonalElevation=8.dp){Tab.values().forEach{t->NavigationBarItem(selected=tab==t,onClick={tab=t},icon={Icon(t.icon,null)},label={Text(t.label,fontSize=9.sp)})}}
        }){pad->
            when(tab){
                Tab.Hub->Hub(Modifier.padding(pad),surface,ink,muted,name,biz,liked,{n->liked=if(n in liked)liked-n else liked+n},{tab=it},{dialog=it})
                Tab.Feed->Feed(Modifier.padding(pad),surface,ink,muted,outline,liked,{n->liked=if(n in liked)liked-n else liked+n},{dialog="post"})
                Tab.Market->Market(Modifier.padding(pad),surface,ink,muted,search,{search=it},{dialog="listing"})
                Tab.Opportunities->Opportunities(Modifier.padding(pad),surface,ink,muted)
                Tab.Messages->Messages(Modifier.padding(pad),surface,ink,muted)
            }
        }
        if(settings)ModalBottomSheet(onDismissRequest={settings=false},containerColor=surface){
            Column(Modifier.fillMaxWidth().padding(18.dp).padding(bottom=25.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text("Quick Settings",fontSize=20.sp,fontWeight=FontWeight.Bold,color=ink)
                listOf("Language / Location Settings","Alert & Notification Settings","Business Profile & Staff Roles","Security & Privacy","Business Verification (CAC)","About RIZQEN CONNECT","Help & Support").forEach{Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).clickable{settings=false;dialog=it}.padding(13.dp),verticalAlignment=Alignment.CenterVertically){Text(it,Modifier.weight(1f),fontSize=12.sp,color=ink);Icon(Icons.Default.ChevronRight,null,tint=muted)}}
                Row(verticalAlignment=Alignment.CenterVertically){Text("Appearance (Light / Dark Mode)",Modifier.weight(1f),color=ink);Switch(dark,{dark=it})}
            }
        }
        if(dialog.isNotBlank())AlertDialog(onDismissRequest={dialog=""},containerColor=surface,title={Text(dialogTitle(dialog),color=ink,fontWeight=FontWeight.Bold)},text={
            Column(verticalArrangement=Arrangement.spacedBy(9.dp)){
                when(dialog){
                    "post"->{Text("Announcement · Product Update · Opportunity · Service Launch",fontSize=11.sp,color=muted);OutlinedTextField(postText,{postText=it},label={Text("Update Content")},minLines=3)}
                    "listing"->{OutlinedTextField(listing,{listing=it},label={Text("Product or Service Name")});Text("Tech · Agriculture · Retail · Manufacturing · Fashion · Real Estate · Logistics",fontSize=11.sp,color=muted);Text("Price in Naira (₦) · Location: FCT Abuja",fontSize=11.sp,color=muted)}
                    "Edit Business Profile"->{OutlinedTextField(name,{name=it},label={Text("Full Name")});OutlinedTextField(biz,{biz=it},label={Text("Business Name")})}
                    "events"->{Text("Abuja SME Growth Summit · ICC Garki · Jan 18, 2027",color=ink);Text("Lagos International Trade Connect · Feb 04, 2027",color=ink)}
                    "analytics"->{Text("Profile Views 1,284  ·  +18% this week",color=ink);Text("Inquiries 42  ·  94% response rate",color=ink)}
                    "notifications"->Text("You are all caught up.",color=muted)
                    else->Text("Preview panel. Live account services will be connected in a later phase.",color=muted)
                }
            }
        },confirmButton={TextButton(onClick={dialog=""}){Text(if(dialog=="post"||dialog=="listing"||dialog=="Edit Business Profile")"Save" else "Close",color=Sky)}},dismissButton={TextButton(onClick={dialog=""}){Text("Cancel",color=muted)}})
    }
}
@Composable private fun TopButton(icon:ImageVector,click:()->Unit){IconButton(onClick=click){Icon(icon,null,tint=MaterialTheme.colorScheme.onBackground)}}
@Composable private fun Hub(modifier:Modifier,surface:Color,ink:Color,muted:Color,name:String,biz:String,liked:Set<String>,onLike:(String)->Unit,onTab:(Tab)->Unit,onDialog:(String)->Unit){
    LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(13.dp)){
        item{
            Column(Modifier.fillMaxWidth().shadow(4.dp,RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFFCBE3EC),Color(0xFFE7F3F7)))).padding(16.dp)){
                Row(verticalAlignment=Alignment.CenterVertically){Avatar("MA",Sky,54);Column(Modifier.weight(1f).padding(start=11.dp)){Text(name,fontSize=17.sp,fontWeight=FontWeight.Bold,color=Ink);Text(biz,fontSize=11.sp,color=Muted);Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Verified,null,tint=Mint,modifier=Modifier.size(13.dp));Text("Founder & Verified Business Owner",fontSize=9.sp,color=Color(0xFF277D68),modifier=Modifier.padding(start=3.dp))}};IconButton(onClick={onDialog("Edit Business Profile")}){Icon(Icons.Default.Edit,null,tint=Ink)}}
                Spacer(Modifier.height(13.dp));Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Pill("RC / ID","RC-7142980",Modifier.weight(1f));Pill("STATUS","Verified",Modifier.weight(1f));Pill("LOCATION","FCT Abuja",Modifier.weight(1f))}
                Spacer(Modifier.height(9.dp));Text("abdulhakeemmustapha337@gmail.com  ·  08051669399",fontSize=9.sp,color=Color(0xFF536875),maxLines=1,overflow=TextOverflow.Ellipsis)
            }
        }
        item{Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){Tile("Social Feed","& Updates","4",Icons.Default.DynamicFeed,Color(0xFFE0F2FE),Modifier.weight(1f)){onTab(Tab.Feed)};Tile("Marketplace","& Services","6",Icons.Default.Storefront,Color(0xFFD1FAE5),Modifier.weight(1f)){onTab(Tab.Market)}}}
        item{Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){Tile("Active","Opportunities","5",Icons.Default.WorkOutline,Color(0xFFFEF3C7),Modifier.weight(1f)){onTab(Tab.Opportunities)};Tile("Messages &","Communities","3",Icons.Default.ChatBubbleOutline,Color(0xFFFCE7F3),Modifier.weight(1f)){onTab(Tab.Messages)}}}
        item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Quick("Events",Icons.Default.Event,Modifier.weight(1f)){onDialog("events")};Quick("Analytics",Icons.Default.Analytics,Modifier.weight(1f)){onDialog("analytics")};Quick("Share Card",Icons.Default.Share,Modifier.weight(1f)){onDialog("Share Business Card")}}}
        item{Row(verticalAlignment=Alignment.CenterVertically){Text("CAC & Verification Status",fontSize=16.sp,fontWeight=FontWeight.Bold,color=ink);Spacer(Modifier.weight(1f));Text("Verified",fontSize=10.sp,color=Mint,fontWeight=FontWeight.Bold)};Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(surface).padding(13.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.VerifiedUser,null,tint=Mint);Column(Modifier.padding(start=10.dp)){Text("Identity verified",fontSize=12.sp,fontWeight=FontWeight.SemiBold,color=ink);Text("Phone & Email confirmed",fontSize=10.sp,color=muted)}}}
        item{Row(verticalAlignment=Alignment.CenterVertically){Text("Business Stories",fontSize=16.sp,fontWeight=FontWeight.Bold,color=ink);Spacer(Modifier.weight(1f));TextButton(onClick={onDialog("post")}){Text("+ Create Post",color=Sky)}};Row(horizontalArrangement=Arrangement.spacedBy(13.dp)){Story("MA","Your Story",Sky,true);Story("AF","Akinola Foods",Mint,false);Story("NF","Northstar",Color(0xFFF59E0B),false);Story("TC","TechCraft",Color(0xFF8B5CF6),false)}}
        item{Row(verticalAlignment=Alignment.CenterVertically){Text("Social Feed & Updates",fontSize=16.sp,fontWeight=FontWeight.Bold,color=ink);Spacer(Modifier.weight(1f));TextButton(onClick={onTab(Tab.Feed)}){Text("View All",color=Sky)}}}
        items(posts.take(2)){p->PostCard(p,surface,ink,muted,p.name in liked,{onLike(p.name)})}
        item{Text("Quick Settings",fontSize=16.sp,fontWeight=FontWeight.Bold,color=ink);listOf("Language / Location Settings","Alert & Notification Settings","Business Profile & Staff Roles","Security & Privacy","Business Verification (CAC)","Appearance (Light / Dark Mode)").forEach{Row(Modifier.fillMaxWidth().padding(vertical=4.dp).clip(RoundedCornerShape(13.dp)).background(surface).clickable{onDialog(it)}.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Settings,null,tint=Sky,modifier=Modifier.size(17.dp));Text(it,Modifier.weight(1f).padding(start=9.dp),fontSize=11.sp,color=ink);Icon(Icons.Default.ChevronRight,null,tint=muted)}}}
    }
}
@Composable private fun Pill(label:String,value:String,modifier:Modifier){Column(modifier.clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha=.75f)).padding(8.dp)){Text(label,fontSize=8.sp,color=Muted,fontWeight=FontWeight.Bold);Text(value,fontSize=9.sp,color=Ink,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)}}
@Composable private fun Tile(title:String,sub:String,count:String,icon:ImageVector,tint:Color,modifier:Modifier,click:()->Unit){Column(modifier.shadow(2.dp,RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surface).clickable(onClick=click).padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(tint),contentAlignment=Alignment.Center){Icon(icon,null,tint=Color(0xFF334155),modifier=Modifier.size(18.dp))};Spacer(Modifier.weight(1f));Icon(Icons.Default.ArrowOutward,null,tint=Muted,modifier=Modifier.size(14.dp))};Text(title,fontSize=11.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onSurface);Text(sub,fontSize=10.sp,color=Muted);Text(count,fontSize=20.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onSurface)}}
@Composable private fun Quick(label:String,icon:ImageVector,modifier:Modifier,click:()->Unit){Column(modifier.clip(RoundedCornerShape(15.dp)).background(MaterialTheme.colorScheme.surface).clickable(onClick=click).padding(11.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(icon,null,tint=Sky);Text(label,fontSize=9.sp,color=MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.SemiBold)}}
@Composable private fun Story(initials:String,label:String,color:Color,add:Boolean){Column(Modifier.width(69.dp),horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.size(54.dp).clip(CircleShape).background(Brush.linearGradient(listOf(color,Color.White))).padding(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),contentAlignment=Alignment.Center){Box(Modifier.size(45.dp).clip(CircleShape).background(color.copy(alpha=.15f)),contentAlignment=Alignment.Center){Text(if(add)"+" else initials,color=color,fontSize=if(add)24.sp else 14.sp,fontWeight=FontWeight.Bold)}};Text(label,fontSize=9.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow=TextOverflow.Ellipsis)}}
@Composable private fun PostCard(p:Post,surface:Color,ink:Color,muted:Color,liked:Boolean,onLike:()->Unit){Column(Modifier.fillMaxWidth().shadow(2.dp,RoundedCornerShape(19.dp)).clip(RoundedCornerShape(19.dp)).background(surface).padding(14.dp)){Row(verticalAlignment=Alignment.CenterVertically){Avatar(p.initials,p.tint,41);Column(Modifier.weight(1f).padding(start=9.dp)){Text(p.name,fontSize=12.sp,fontWeight=FontWeight.Bold,color=ink,maxLines=1,overflow=TextOverflow.Ellipsis);Text(p.category+" · "+p.city,fontSize=9.sp,color=muted)};Text(p.time,fontSize=9.sp,color=muted)};Spacer(Modifier.height(10.dp));Text(p.body,fontSize=12.sp,lineHeight=18.sp,color=ink);Spacer(Modifier.height(8.dp));HorizontalDivider(color=Color(0xFFE8EDF1));Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick=onLike,contentPadding=PaddingValues(horizontal=4.dp)){Icon(if(liked)Icons.Default.Favorite else Icons.Default.FavoriteBorder,null,tint=if(liked)Color.Red else muted,modifier=Modifier.size(17.dp));Text(if(liked)"Liked" else p.likes.toString(),fontSize=10.sp,color=muted)};TextButton(onClick={},contentPadding=PaddingValues(horizontal=4.dp)){Icon(Icons.Default.ModeCommentOutline,null,tint=muted,modifier=Modifier.size(17.dp));Text(p.comments.toString(),fontSize=10.sp,color=muted)};Spacer(Modifier.weight(1f));IconButton(onClick={},modifier=Modifier.size(30.dp)){Icon(Icons.Default.Share,null,tint=muted,modifier=Modifier.size(17.dp))}}}}
@Composable private fun Feed(modifier:Modifier,surface:Color,ink:Color,muted:Color,outline:Color,liked:Set<String>,onLike:(String)->Unit,onCreate:()->Unit){LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){item{Heading("Social Feed & Updates","Business stories, announcements and opportunities");Button(onClick=onCreate,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Add,null);Text("Create Post")}};item{Text("Recommended     Following     My State     All 36 States + FCT",fontSize=10.sp,color=muted)};items(posts){p->PostCard(p,surface,ink,muted,p.name in liked,{onLike(p.name)})}}}
@Composable private fun Market(modifier:Modifier,surface:Color,ink:Color,muted:Color,query:String,onQuery:(String)->Unit,onAdd:()->Unit){Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(11.dp)){Heading("Marketplace & Services","Discover products, services and suppliers.");OutlinedTextField(query,onQuery,Modifier.fillMaxWidth(),placeholder={Text("Search products, services, suppliers...")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true,shape=RoundedCornerShape(14.dp));Button(onClick=onAdd,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.Add,null);Text("Add Listing")};listOf("Products & Services","Supplier Network","Request a Quote","Featured Listings").forEach{Feature(it,"Discover businesses, suppliers and offerings.",Icons.Default.Inventory2,surface,ink,muted)}}}
@Composable private fun Opportunities(modifier:Modifier,surface:Color,ink:Color,muted:Color){LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){item{Heading("Active Opportunities & Tenders","Find partnerships, suppliers, contracts and investments.")};items(listOf("Distributor Partnership — Kano","SME Growth Investment — Abuja","Agricultural Supply Contract — Kaduna","Retail Expansion Joint Venture — Lagos","Technology Services Tender — FCT")){Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(surface).padding(14.dp)){Text("OPEN OPPORTUNITY",fontSize=9.sp,color=Mint,fontWeight=FontWeight.Bold);Text(it,fontSize=13.sp,fontWeight=FontWeight.Bold,color=ink);Text("Published by a Nigerian business · Preview",fontSize=10.sp,color=muted);TextButton(onClick={}){Text("Apply / Inquire",color=Sky)}}}}}
@Composable private fun Messages(modifier:Modifier,surface:Color,ink:Color,muted:Color){LazyColumn(modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(11.dp)){item{Heading("Messages & Communities","Direct chats and business communities.")};items(listOf("Akinola Foods & Supplies","Northstar Fashion House","TechCraft Solutions")){Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(surface).padding(13.dp),verticalAlignment=Alignment.CenterVertically){Avatar(it.take(2).uppercase(),Sky);Column(Modifier.weight(1f).padding(start=10.dp)){Text(it,fontSize=12.sp,fontWeight=FontWeight.Bold,color=ink);Text("Business conversation preview",fontSize=10.sp,color=muted)};Icon(Icons.Default.ChevronRight,null,tint=muted)}};item{Feature("Communities","Connect with people in your industry.",Icons.Default.Groups,surface,ink,muted);Text("Messaging preview · Not connected to a live server yet.",fontSize=10.sp,color=muted)}}}
@Composable private fun Feature(title:String,desc:String,icon:ImageVector,surface:Color,ink:Color,muted:Color){Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(surface).padding(13.dp),verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=Sky);Column(Modifier.weight(1f).padding(start=10.dp)){Text(title,fontSize=12.sp,fontWeight=FontWeight.Bold,color=ink);Text(desc,fontSize=10.sp,color=muted)};Icon(Icons.Default.ChevronRight,null,tint=muted)}}
@Composable private fun Heading(title:String,sub:String){Column(verticalArrangement=Arrangement.spacedBy(4.dp)){Text(title,fontSize=22.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onBackground);Text(sub,fontSize=11.sp,color=MaterialTheme.colorScheme.onBackground.copy(alpha=.68f),lineHeight=16.sp)}}
@Composable private fun Avatar(initials:String,color:Color,size:Int=44){Box(Modifier.size(size.dp).clip(CircleShape).background(Brush.linearGradient(listOf(color.copy(alpha=.85f),color.copy(alpha=.45f)))),contentAlignment=Alignment.Center){Text(initials,color=Color.White,fontSize=(size/3).sp,fontWeight=FontWeight.Bold)}}
private fun dialogTitle(key:String)=when(key){"post"->"Publish Business Update";"listing"->"Add Marketplace Listing";"events"->"Upcoming Business Events";"analytics"->"Business Analytics";"notifications"->"Notifications";else->key}

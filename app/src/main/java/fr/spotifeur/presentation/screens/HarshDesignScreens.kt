package fr.spotifeur.presentation.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import androidx.navigation.NavHostController
import fr.spotifeur.BuildConfig
import fr.spotifeur.R
import fr.spotifeur.SpotifeurModel
import fr.spotifeur.data.MusicKind
import fr.spotifeur.data.preferences.LauncherIconManager
import fr.spotifeur.data.model.toSong
import fr.spotifeur.presentation.navigation.Screen
import fr.spotifeur.presentation.navigation.navigateSafely
import fr.spotifeur.ui.theme.LocalHarshAppearance
import fr.spotifeur.ui.theme.liquidGlassSurface

@Composable internal fun hr(en: String, hi: String): String = if (LocalHarshAppearance.current.hindi) hi else en

@Composable internal fun HarshAppearanceSettings(model: SpotifeurModel) {
    val profile by model.experience.state.collectAsStateWithLifecycle()
    Text(hr("Customize Your Experience", "अपना अनुभव चुनें"), style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.padding(vertical = 16.dp), fontWeight = FontWeight.Bold)
    @Composable fun identity(title: String, value: String, caption: String, color: Color) {
        val selected = profile.appearance == value
        Card(onClick = { model.experience.update { it.copy(appearance = value) } },
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                .liquidGlassSurface(RoundedCornerShape(24.dp))
                .border(if (selected) 2.dp else 0.dp, if (selected) color else Color.Transparent, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(if (value == "green_dark") R.drawable.harsh_approved_logo_green else R.drawable.harsh_approved_logo), null,
                    Modifier.size(60.dp).clip(RoundedCornerShape(16.dp)))
                Column(Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(caption, style = MaterialTheme.typography.bodySmall)
                }
                RadioButton(selected, onClick = null)
            }
        }
    }
    identity("Spotify UI · Green", "green_dark", hr("Black with neon green", "काला और निऑन हरा"), Color(0xFF1ED760))
    identity("Anime Dark", "anime_dark", hr("Black with neon purple", "काला और निऑन बैंगनी"), Color(0xFFB52CFF))
    identity("Light Theme", "anime_light", hr("White, lavender and purple", "सफ़ेद, लैवेंडर और बैंगनी"), Color(0xFF780AF4))
    identity("Liquid Glass", "liquid_glass", hr("Frosted violet glass with soft highlights", "बैंगनी फ्रॉस्टेड ग्लास और हल्की चमक"), Color(0xFFD6A7FF))
    HarshAppIconSettings(model)
    SwitchSettingItem(hr("Classic artwork carousel", "क्लासिक आर्टवर्क कैरोसेल"),
        hr("Keep the original swipeable album presentation instead of vinyl", "विनाइल की जगह पुराना स्वाइप करने वाला एल्बम लेआउट रखें"),
        profile.classicArtwork, { checked -> model.experience.update { it.copy(classicArtwork = checked) } })
}

@Composable
internal fun HarshAppIconSettings(model: SpotifeurModel) {
    val profile by model.experience.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val iconUpdatedMessage = hr("App icon updated", "ऐप आइकन बदल गया")
    val iconFailedMessage = hr("Could not change app icon", "ऐप आइकन नहीं बदल सका")
    val choices = listOf(
        Triple("original", hr("Harsh Green", "हर्ष ग्रीन"), R.drawable.harsh_approved_logo_green),
        Triple("anime_purple", hr("Anime Purple", "एनीमे पर्पल"), R.drawable.harsh_approved_logo),
        Triple("liquid_glass", hr("Glass Note", "ग्लास नोट"), R.drawable.ic_launcher_foreground_glass),
        Triple("aurora", hr("Aurora Wave", "ऑरोरा वेव"), R.drawable.harsh_approved_logo_green),
    )
    Text(hr("App icon", "ऐप आइकन"), style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
    Text(hr("Choose the icon shown on your home screen", "होम स्क्रीन पर दिखने वाला आइकन चुनें"),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp))
    choices.chunked(2).forEach { row ->
        Row(Modifier.fillMaxWidth()) {
            row.forEach { (key, label, logo) ->
                val selected = profile.appIcon == key
                val glass = key == "liquid_glass"
                val swatch = when (key) {
                    "original", "aurora" -> Brush.linearGradient(listOf(Color(0xFF062116), Color(0xFF14B86A)))
                    "anime_purple" -> Brush.linearGradient(listOf(Color(0xFF120624), Color(0xFF9A27FF)))
                    else -> Brush.linearGradient(listOf(Color(0xFF111827), Color(0xFF9870D9), Color(0xFFE4D1FF)))
                }
                Surface(
                    onClick = {
                        if (LauncherIconManager.apply(context, key)) {
                            model.experience.update { it.copy(appIcon = key) }
                            Toast.makeText(context, iconUpdatedMessage, Toast.LENGTH_SHORT).show()
                        } else Toast.makeText(context, iconFailedMessage, Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 5.dp)
                        .liquidGlassSurface(RoundedCornerShape(22.dp))
                        .border(if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = .15f),
                            RoundedCornerShape(22.dp)),
                ) {
                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(swatch), contentAlignment = Alignment.Center) {
                            Image(painterResource(logo), label, Modifier.fillMaxSize().padding(7.dp).clip(RoundedCornerShape(14.dp)))
                            if (glass) Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(14.dp)
                                .background(Color.White.copy(alpha = .14f), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)))
                        }
                        Text(label, modifier = Modifier.padding(top = 8.dp),
                            style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp).padding(top = 2.dp))
                    }
                }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

/** Fixed banner is never bound to currentSong artwork. Buttons only dispatch existing player actions. */
@Composable internal fun HarshHomeHeader(model: SpotifeurModel, navController: NavHostController) {
    val suggestions by model.homeSuggestions.collectAsStateWithLifecycle()
    val recent by model.recent.collectAsStateWithLifecycle()
    val player by model.ui.stablePlayerState.collectAsStateWithLifecycle()
    val canPlay = player.currentSong != null || recent.any { it.kind == MusicKind.Track } || suggestions.tracks.isNotEmpty()
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(onClick = { navController.navigateSafely(Screen.Search.route) }, shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth().liquidGlassSurface(RoundedCornerShape(28.dp))) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Search, null)
                Text(hr("Search songs, artists, albums…", "गाने, कलाकार, एल्बम खोजें…"), Modifier.padding(start = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        val banner = when (LocalHarshAppearance.current.appearance) {
            "green_dark" -> R.drawable.harsh_reference_banner_green
            "anime_light" -> R.drawable.harsh_reference_banner_light
            else -> R.drawable.harsh_reference_banner_dark_hd
        }
        // The repository artwork preserves the reference identity. Replace only its baked-in
        // greeting with a live local-time greeting, and add a restrained animated CTA halo.
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        var greeting by remember { mutableStateOf(currentHomeGreeting()) }
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    greeting = currentHomeGreeting()
                    delay(60_000L)
                }
            }
        }
        val glow = remember { Animatable(0.28f) }
        LaunchedEffect(lifecycle) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    glow.animateTo(0.72f, tween(900))
                    glow.animateTo(0.28f, tween(900))
                }
            }
        }
        val bannerAccent = MaterialTheme.colorScheme.primary
        Box(Modifier.fillMaxWidth().aspectRatio(1.94f).clip(RoundedCornerShape(22.dp))) {
            Image(painterResource(banner), "Keep Listening. Music makes life better.", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Row(
                Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 23.dp)
                    .width(144.dp).height(31.dp).clip(RoundedCornerShape(20.dp))
                    .background(if (LocalHarshAppearance.current.green) Color(0xFF00140A) else Color(0xFF120424))
                    .border(1.dp, bannerAccent.copy(alpha = .9f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(greeting.text, color = Color.White, style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                Text(" ${greeting.emoji}", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
            }
            Box(Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 27.dp)
                .width(158.dp).height(40.dp)
                .border(1.dp, bannerAccent.copy(alpha = glow.value), RoundedCornerShape(24.dp))
                .clickable(enabled = canPlay, role = androidx.compose.ui.semantics.Role.Button,
                    onClickLabel = "Play Now") {
                    when {
                        player.currentSong != null -> { if (!player.isPlaying) model.ui.playPause(); model.ui.togglePlayerSheetState() }
                        else -> {
                            val tracks = recent.filter { it.kind == MusicKind.Track }.ifEmpty { suggestions.tracks }
                            tracks.firstOrNull()?.let { model.ui.playSongs(tracks.map { it.toSong() }, it.toSong(), "Keep Listening") }
                        }
                    }
                }.semantics { contentDescription = "Play Now" })
        }
    }
}

@Composable fun HarshProfileScreen(model: SpotifeurModel, navController: NavHostController) {
    SettingsScaffold(hr("Profile", "प्रोफ़ाइल"), navController) {
        Image(painterResource(if (LocalHarshAppearance.current.green) R.drawable.harsh_approved_logo_green else R.drawable.harsh_approved_logo), null, Modifier.padding(16.dp).size(80.dp))
        Text("HARSH MUSIC", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Your Music. Your World.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))
        val links = listOf(
            Triple(hr("Appearance", "रंग और रूप"), Icons.Rounded.Palette, Screen.SettingsCategory.createRoute("appearance")),
            Triple(hr("Music preferences", "संगीत की पसंद"), Icons.Rounded.MusicNote, Screen.SettingsCategory.createRoute("music_preferences")),
            Triple(hr("Listening history", "सुने गए गाने"), Icons.Rounded.History, Screen.History.route),
            Triple(hr("Settings", "सेटिंग्स"), Icons.Rounded.Settings, Screen.Settings.route),
            Triple(hr("Support Harsh", "हर्ष को सपोर्ट करें"), Icons.Rounded.Favorite, Screen.SettingsCategory.createRoute("support_harsh")),
            Triple(hr("About HARSH MUSIC", "हर्ष म्यूज़िक के बारे में"), Icons.Rounded.Info, Screen.SettingsCategory.createRoute("about_harsh")),
        )
        links.forEach { (label, icon, route) ->
            Surface(onClick = { navController.navigateSafely(route) }, shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).liquidGlassSurface(RoundedCornerShape(20.dp)),
                color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                    Text(label, Modifier.padding(start = 16.dp), fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Text("Made by Harsh · ${BuildConfig.VERSION_NAME}", Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
    }
}

internal object HarshSupport {
    const val UPI_ID = "pmharsh@fam"
    const val UPI_URI = "upi://pay?pa=pmharsh%40fam&pn=Harsh&cu=INR"
    const val WEBSITE = "https://new-profotilo-flame.vercel.app/"
}

private fun openExternal(context: Context, uri: String, chrome: Boolean = false): Boolean {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    if (chrome) {
        try { context.startActivity(Intent(intent).setPackage("com.android.chrome")); return true }
        catch (_: android.content.ActivityNotFoundException) { /* Browser fallback below. */ }
        catch (_: SecurityException) { }
    }
    return try { context.startActivity(intent); true }
    catch (_: android.content.ActivityNotFoundException) { false }
    catch (_: SecurityException) { false }
}

@Composable internal fun HarshSupportSettings(navController: NavHostController) {
    val context = LocalContext.current
    val copied = hr("UPI ID copied", "UPI ID कॉपी हो गई")
    val missing = hr("No UPI app found. Scan the QR with another device or copy the UPI ID.", "UPI ऐप नहीं मिला। दूसरे फ़ोन से QR स्कैन करें या UPI ID कॉपी करें।")
    SettingsScaffold(hr("Support Harsh", "हर्ष को सपोर्ट करें"), navController) {
        Text(hr("Enjoying HARSH MUSIC?", "HARSH MUSIC पसंद आ रहा है?"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))
        Text(hr("A small contribution helps support future improvements. Donations are completely optional and do not unlock paid features.", "एक छोटी सी मदद ऐप को बेहतर बनाने में सहयोग करती है। डोनेशन पूरी तरह वैकल्पिक है; इससे कोई पेड सुविधा अनलॉक नहीं होती।"))
        Button(onClick = { if (!openExternal(context, HarshSupport.UPI_URI)) Toast.makeText(context, missing, Toast.LENGTH_LONG).show() }, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(hr("Pay via UPI", "UPI से भुगतान करें"))
        }
        Text(hr("If direct payment does not open, scan this QR using your UPI app on another device, or copy the UPI ID below. Verify the recipient in your UPI app before approving payment.", "अगर सीधा भुगतान न खुले, तो दूसरे फ़ोन के UPI ऐप से यह QR स्कैन करें या नीचे दी UPI ID कॉपी करें। भुगतान से पहले अपने UPI ऐप में प्राप्तकर्ता जाँच लें।"), style = MaterialTheme.typography.bodyMedium)
        Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.harsh_support_qr), hr("Payment QR for pmharsh@fam", "pmharsh@fam का पेमेंट QR"), Modifier.size(260.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(8.dp))
        }
        Text(HarshSupport.UPI_ID, Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        OutlinedButton(onClick = {
            (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("UPI ID", HarshSupport.UPI_ID))
            Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
        }, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Icon(Icons.Rounded.ContentCopy, null); Spacer(Modifier.width(8.dp)); Text(hr("Copy UPI ID", "UPI ID कॉपी करें"))
        }
        OutlinedButton(onClick = { if (!openExternal(context, HarshSupport.WEBSITE, chrome = true)) Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show() }, modifier = Modifier.fillMaxWidth()) {
            Text(hr("Visit Harsh’s website", "हर्ष की वेबसाइट खोलें"))
        }
        Text(hr("Never share your UPI PIN. HARSH MUSIC does not collect payment credentials or confirm payment success.", "अपना UPI PIN कभी साझा न करें। HARSH MUSIC पेमेंट की निजी जानकारी नहीं लेता और भुगतान सफल होने की पुष्टि नहीं करता।"), Modifier.padding(vertical = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

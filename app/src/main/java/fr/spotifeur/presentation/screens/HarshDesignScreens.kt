package fr.spotifeur.presentation.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import fr.spotifeur.BuildConfig
import fr.spotifeur.R
import fr.spotifeur.SpotifeurModel
import fr.spotifeur.data.MusicKind
import fr.spotifeur.data.model.toSong
import fr.spotifeur.presentation.navigation.Screen
import fr.spotifeur.presentation.navigation.navigateSafely
import fr.spotifeur.ui.theme.LocalHarshAppearance

@Composable internal fun hr(en: String, hi: String): String = if (LocalHarshAppearance.current.hindi) hi else en

@Composable internal fun HarshAppearanceSettings(model: SpotifeurModel) {
    val profile by model.experience.state.collectAsStateWithLifecycle()
    Text(hr("Customize Your Experience", "अपना अनुभव चुनें"), style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.padding(vertical = 16.dp), fontWeight = FontWeight.Bold)
    @Composable fun identity(title: String, caption: String, green: Boolean) {
        val selected = profile.green == green
        val color = if (green) Color(0xFF1DB954) else Color(0xFFA855F7)
        Card(onClick = { model.experience.update { it.copy(appearance = if (green) "green_light" else "anime_dark") } },
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).border(if (selected) 2.dp else 0.dp, if (selected) color else Color.Transparent, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(68.dp).clip(RoundedCornerShape(18.dp)).background(if (green) Color.White else Color(0xFF171025)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PlayCircle, null, Modifier.size(44.dp), tint = color)
                }
                Column(Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text(caption, style = MaterialTheme.typography.bodySmall)
                }
                RadioButton(selected, onClick = null)
            }
        }
    }
    identity("Spotify UI · Green", hr("Clean, modern and green", "साफ़, आधुनिक और हरा"), true)
    identity("Anime UI", hr("Cinematic, expressive and purple", "सिनेमाई और खूबसूरत बैंगनी"), false)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(false, true).forEach { dark ->
            val value = (if (profile.green) "green_" else "anime_") + if (dark) "dark" else "light"
            FilterChip(selected = profile.appearance == value,
                onClick = { model.experience.update { it.copy(appearance = value) } },
                label = { Text(if (dark) hr("Dark mode", "डार्क मोड") else hr("Light mode", "लाइट मोड")) },
                leadingIcon = { Icon(if (dark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode, null, Modifier.size(18.dp)) })
        }
    }
    SwitchSettingItem(hr("Classic artwork carousel", "क्लासिक आर्टवर्क कैरोसेल"),
        hr("Keep the original swipeable album presentation instead of vinyl", "विनाइल की जगह पुराना स्वाइप करने वाला एल्बम लेआउट रखें"),
        profile.classicArtwork, { checked -> model.experience.update { it.copy(classicArtwork = checked) } })
}

/** Fixed banner is never bound to currentSong artwork. Buttons only dispatch existing player actions. */
@Composable internal fun HarshHomeHeader(model: SpotifeurModel, navController: NavHostController) {
    val suggestions by model.homeSuggestions.collectAsStateWithLifecycle()
    val recent by model.recent.collectAsStateWithLifecycle()
    val player by model.ui.stablePlayerState.collectAsStateWithLifecycle()
    val canPlay = player.currentSong != null || recent.any { it.kind == MusicKind.Track } || suggestions.tracks.isNotEmpty()
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(onClick = { navController.navigateSafely(Screen.Search.route) }, shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Search, null)
                Text(hr("Search songs, artists, albums…", "गाने, कलाकार, एल्बम खोजें…"), Modifier.padding(start = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Box(Modifier.fillMaxWidth().height(196.dp).clip(RoundedCornerShape(28.dp))) {
            Image(painterResource(R.drawable.harsh_anime_banner), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xE0080510), Color(0x60080510), Color.Transparent))))
            Column(Modifier.padding(22.dp).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                Text(hr("Keep Listening", "सुनते रहें"), color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(hr("Music makes life better.", "संगीत से ज़िंदगी और खूबसूरत।"), color = Color(0xFFE8E0F1), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(18.dp))
                Button(enabled = canPlay, onClick = {
                    when {
                        player.currentSong != null -> { if (!player.isPlaying) model.ui.playPause(); model.ui.togglePlayerSheetState() }
                        else -> {
                            val tracks = recent.filter { it.kind == MusicKind.Track }.ifEmpty { suggestions.tracks }
                            tracks.firstOrNull()?.let { model.ui.playSongs(tracks.map { it.toSong() }, it.toSong(), "Keep Listening") }
                        }
                    }
                }) { Icon(Icons.Rounded.PlayArrow, null); Text(hr("Play Now", "अभी सुनें")) }
            }
        }
    }
}

@Composable fun HarshProfileScreen(model: SpotifeurModel, navController: NavHostController) {
    SettingsScaffold(hr("Profile", "प्रोफ़ाइल"), navController) {
        Icon(painterResource(R.drawable.ic_harsh_music), null, Modifier.padding(16.dp).size(80.dp), tint = if (LocalHarshAppearance.current.green) MaterialTheme.colorScheme.primary else Color.Unspecified)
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
            Surface(onClick = { navController.navigateSafely(route) }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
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

package com.spinelauncher.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Drafts
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector
import com.spinelauncher.data.AppEntry

/**
 * Provides razor-sharp architectural vector glyphs for common Android & Samsung flagship apps
 * so Spine icons always render with crisp geometric lines and zero raster fog/blur.
 */
object BespokeGlyphLibrary {

    fun resolveGlyph(app: AppEntry): ImageVector? {
        val pkg = app.packageName.lowercase()
        val lbl = app.label.lowercase().trim()

        return when {
            // Streaming & Video
            pkg.contains("netflix") || lbl == "netflix" -> Icons.Outlined.Movie
            pkg.contains("youtube") && !pkg.contains("music") -> Icons.Outlined.PlayArrow
            pkg.contains("twitch") || pkg.contains("plex") || pkg.contains("disney") || pkg.contains("hulu") || pkg.contains("primevideo") -> Icons.Outlined.LiveTv
            pkg.contains("tiktok") || pkg.contains("musically") -> Icons.Outlined.Videocam
            pkg.contains("zoom") || pkg.contains("tachyon") || pkg.contains("meetings") || pkg.contains("webex") || lbl == "meet" || lbl == "zoom" -> Icons.Outlined.Videocam

            // Photography & Gallery
            pkg.contains("camera") || lbl == "camera" -> Icons.Outlined.PhotoCamera
            pkg.contains("gallery") || pkg.contains("photos") || lbl == "gallery" || lbl == "photos" -> Icons.Outlined.Collections

            // Maps & Transit
            pkg.contains("maps") || pkg.contains("waze") || lbl == "maps" -> Icons.Outlined.Map
            pkg.contains("uber") || pkg.contains("lyft") -> Icons.Outlined.DirectionsCar

            // AI Assistants
            pkg.contains("openai") || pkg.contains("anthropic") || pkg.contains("perplexity") || pkg.contains("bard") || pkg.contains("copilot") ||
                lbl.contains("chatgpt") || lbl == "claude" || lbl == "gemini" || lbl == "copilot" -> Icons.Outlined.AutoAwesome

            // Collaboration & Social
            pkg.contains("teams") || lbl == "teams" -> Icons.Outlined.Groups
            pkg.contains("linkedin") || lbl == "linkedin" -> Icons.Outlined.WorkOutline
            pkg.contains("reddit") || lbl == "reddit" -> Icons.Outlined.Forum
            pkg.contains("discord") || pkg.contains("slack") || lbl == "slack" || lbl == "discord" -> Icons.Outlined.Tag
            pkg.contains("instagram") || lbl == "instagram" -> Icons.Outlined.PhotoCamera
            pkg.contains("twitter") || pkg == "com.twitter.android" || pkg.contains("threads") || pkg.contains("bsky") || lbl == "x" -> Icons.Outlined.Tag
            pkg.contains("snapchat") || pkg.contains("facebook.orca") || lbl == "messenger" -> Icons.AutoMirrored.Outlined.Chat
            pkg.contains("facebook.katana") || lbl == "facebook" -> Icons.Outlined.Groups

            // Health & Fitness
            pkg.contains("strava") || pkg.contains("shealth") || pkg.contains("fitness") || lbl.contains("fit") || lbl.contains("health") -> Icons.AutoMirrored.Outlined.DirectionsRun
            pkg.contains("whoop") || pkg.contains("oura") || pkg.contains("garmin") -> Icons.Outlined.HealthAndSafety

            // Communication
            pkg.contains("contacts") || lbl == "contacts" -> Icons.Outlined.Person
            pkg.contains("dialer") || pkg.contains("telecom") || pkg.contains("incall") || lbl == "phone" -> Icons.Outlined.Call
            pkg.contains("messag") || pkg.contains("whatsapp") || pkg.contains("signal") || pkg.contains("telegram") || lbl == "messages" -> Icons.AutoMirrored.Outlined.Chat
            pkg.contains("outlook") || lbl == "outlook" -> Icons.Outlined.Drafts
            pkg == "com.google.android.gm" || pkg.endsWith(".gm") || pkg.contains("gmail") ||
                pkg.contains("email") || pkg.contains("mail") || lbl == "gmail" || lbl == "mail" -> Icons.Outlined.Email

            // Browsers
            pkg.contains("chrome") || pkg.contains("sbrowser") || pkg.contains("firefox") || pkg.contains("brave") || pkg.contains("emmx") ||
                pkg.contains("edge") || lbl.contains("browser") || lbl == "chrome" -> Icons.Outlined.Public
            pkg.contains("duckduckgo") || pkg.contains("opera") -> Icons.Outlined.Explore

            // Music & Audio
            pkg.contains("spotify") || pkg.contains("youtubemusic") || pkg.contains("apple.android.music") || pkg.contains("tidal") || lbl == "music" -> Icons.Outlined.MusicNote
            pkg.contains("audible") || pkg.contains("podcast") || pkg.contains("pocketcasts") || pkg.contains("soundcloud") -> Icons.Outlined.Headphones
            pkg.contains("voicenote") || pkg.contains("recorder") || lbl.contains("recorder") -> Icons.Outlined.Mic

            // Documents, Office & Productivity
            pkg.contains("editors.sheets") || pkg.contains("excel") || lbl == "sheets" || lbl == "excel" -> Icons.Outlined.GridOn
            pkg.contains("editors.slides") || pkg.contains("powerpoint") || lbl == "slides" || lbl == "powerpoint" -> Icons.Outlined.Slideshow
            pkg.contains("editors.docs") || pkg.contains("office.word") || pkg.contains("acrobat") || pkg.contains("pdf") ||
                lbl == "docs" || lbl == "word" -> Icons.Outlined.Description
            pkg.contains("tasks") || pkg.contains("todos") || pkg.contains("todoist") || pkg.contains("ticktick") ||
                pkg.contains("trello") || pkg.contains("jira") || pkg.contains("asana") || lbl == "tasks" || lbl == "to do" -> Icons.Outlined.CheckCircle
            pkg.contains("calendar") || lbl == "calendar" -> Icons.Outlined.CalendarToday
            pkg.contains("notes") || pkg.contains("keep") || pkg.contains("obsidian") || pkg.contains("notion") || pkg.contains("onenote") ||
                lbl == "notes" || lbl == "keep" || lbl == "onenote" -> Icons.Outlined.EditNote
            pkg.contains("clock") || pkg.contains("deskclock") || lbl == "clock" -> Icons.Outlined.Alarm
            pkg.contains("calc") || lbl == "calculator" -> Icons.Outlined.Calculate
            pkg.contains("myfiles") || pkg.contains("documentsui") || pkg.contains("files") || lbl == "my files" || lbl == "files" -> Icons.Outlined.Folder
            pkg.contains("drive") || pkg.contains("dropbox") || pkg.contains("onedrive") || lbl == "drive" || lbl == "onedrive" -> Icons.Outlined.Cloud
            pkg.contains("translate") -> Icons.Outlined.Translate
            pkg.contains("kindle") || pkg.contains("books") -> Icons.AutoMirrored.Outlined.MenuBook
            pkg.contains("termux") -> Icons.Outlined.Terminal
            pkg.contains("github") || pkg.contains("vscode") -> Icons.Outlined.Code

            // Shopping, Finance & Smart Home
            pkg.contains("amazon") || pkg.contains("shopping") -> Icons.Outlined.ShoppingBag
            pkg.contains("vending") || pkg.contains("galaxyapps") || lbl.contains("play store") -> Icons.Outlined.Storefront
            pkg.contains("wallet") || pkg.contains("spay") || pkg.contains("paypal") || pkg.contains("venmo") || pkg.contains("cash") -> Icons.Outlined.AccountBalanceWallet
            pkg.contains("chase") || pkg.contains("bank") || pkg.contains("capitalone") || pkg.contains("amex") ||
                pkg.contains("dfas") || pkg.contains("mypay") || pkg.contains("usaa") || pkg.contains("navyfed") ||
                lbl.contains("dfas") || lbl.contains("mypay") -> Icons.Outlined.AccountBalance
            pkg.contains("smarthome") || pkg.contains("smartthings") || pkg.contains("chromecast") -> Icons.Outlined.Home
            pkg.contains("weather") -> Icons.Outlined.WbSunny
            pkg.contains("1password") || pkg.contains("bitwarden") || pkg.contains("authenticator") || pkg.contains("authy") -> Icons.Outlined.Lock
            pkg.contains("settings") || lbl == "settings" -> Icons.Outlined.Settings

            else -> null
        }
    }
}

package com.spinelauncher.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Process
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Powers Universal Search beyond apps: Contacts (Call/SMS), dynamic/manifest App Shortcuts,
 * and instant Web Search fallback.
 */
class UniversalSearchRepository(private val context: Context) {

    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps

    suspend fun searchContacts(query: String): List<ContactSearchResult> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return emptyList()

        return withContext(Dispatchers.IO) {
            runCatching {
                val results = mutableListOf<ContactSearchResult>()
                val seenNames = HashSet<String>()
                val projection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone._ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                )
                val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
                val args = arrayOf("%$trimmed%")

                context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    projection,
                    selection,
                    args,
                    "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
                )?.use { cursor ->
                    while (cursor.moveToNext() && results.size < 3) {
                        val id = cursor.getString(0) ?: continue
                        val name = cursor.getString(1)?.trim().orEmpty()
                        val number = cursor.getString(2)?.trim().orEmpty()
                        if (name.isNotEmpty() && number.isNotEmpty() && seenNames.add(name.lowercase())) {
                            results.add(ContactSearchResult(id, name, number))
                        }
                    }
                }
                results
            }.getOrDefault(emptyList())
        }
    }

    suspend fun searchShortcuts(
        query: String,
        appsByPackage: Map<String, AppEntry>
    ): List<ShortcutSearchResult> {
        val trimmed = query.trim().lowercase()
        if (trimmed.length < 2) return emptyList()

        return withContext(Dispatchers.IO) {
            if (!launcherApps.hasShortcutHostPermission()) return@withContext emptyList()
            runCatching {
                val q = LauncherApps.ShortcutQuery().apply {
                    setQueryFlags(
                        LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                            LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                            LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                    )
                }
                val all = launcherApps.getShortcuts(q, Process.myUserHandle()).orEmpty()
                all.mapNotNull { sc ->
                    val label = (sc.shortLabel ?: sc.longLabel)?.toString()?.trim().orEmpty()
                    if (label.isEmpty()) return@mapNotNull null
                    val appLabel = appsByPackage[sc.`package`]?.label ?: sc.`package`
                    val matches = label.lowercase().contains(trimmed) ||
                        "$appLabel $label".lowercase().contains(trimmed)
                    if (!matches) null
                    else ShortcutSearchResult(
                        id = "${sc.`package`}/${sc.id}",
                        packageName = sc.`package`,
                        label = label,
                        appLabel = appLabel,
                        shortcutInfo = sc
                    )
                }.take(3)
            }.getOrDefault(emptyList())
        }
    }

    suspend fun getShortcutsForPackage(
        packageName: String,
        appLabel: String
    ): List<ShortcutSearchResult> {
        return withContext(Dispatchers.IO) {
            if (!launcherApps.hasShortcutHostPermission()) return@withContext emptyList()
            runCatching {
                val q = LauncherApps.ShortcutQuery().apply {
                    setPackage(packageName)
                    setQueryFlags(
                        LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                            LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                            LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
                    )
                }
                launcherApps.getShortcuts(q, Process.myUserHandle()).orEmpty()
                    .mapNotNull { sc ->
                        val label = (sc.shortLabel ?: sc.longLabel)?.toString()?.trim().orEmpty()
                        if (label.isEmpty()) null
                        else ShortcutSearchResult(
                            id = "${sc.`package`}/${sc.id}",
                            packageName = sc.`package`,
                            label = label,
                            appLabel = appLabel,
                            shortcutInfo = sc
                        )
                    }
                    .take(3)
            }.getOrDefault(emptyList())
        }
    }

    fun launchShortcut(shortcut: ShortcutSearchResult): Boolean {
        return runCatching {
            launcherApps.startShortcut(shortcut.shortcutInfo, null, null)
            true
        }.getOrDefault(false)
    }

    fun dialContact(phoneNumber: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phoneNumber)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun messageContact(phoneNumber: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(phoneNumber)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun launchWebSearch(query: String) {
        val encoded = Uri.encode(query.trim())
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

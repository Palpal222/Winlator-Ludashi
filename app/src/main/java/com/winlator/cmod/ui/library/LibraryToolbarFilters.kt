package com.winlator.cmod.ui.library

import android.content.Context
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.Toolbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import com.winlator.cmod.MainActivity
import com.winlator.cmod.R
import com.winlator.cmod.ui.theme.WinlatorShapes
import com.winlator.cmod.ui.theme.WinlatorThemeManager
import com.winlator.cmod.ui.theme.WinlatorTypography
import com.winlator.cmod.ui.theme.winlatorColorScheme
import com.winlator.cmod.ui.uiStr

internal object LibraryFilterState {
    val filterName: MutableState<String> = mutableStateOf(LibraryFilter.All.name)
    private var mask: MutableState<Int>? = null

    fun storeMask(context: Context): MutableState<Int> {
        mask?.let { return it }
        val created = mutableStateOf(
            context.getSharedPreferences("library_compose_state", 0).getInt("store-mask", 15)
        )
        mask = created
        return created
    }
}

object LibraryToolbarFilters {
    private const val VIEW_TAG = "library_toolbar_filters"
    private var savedTitle: CharSequence? = null
    private var currentOwner: Any? = null

    internal fun install(
        activity: MainActivity,
        owner: Any,
        filterName: MutableState<String>,
        storeMask: MutableState<Int>,
        showUninstalled: MutableState<Boolean>,
        changeStores: (Int) -> Unit
    ) {
        val toolbar = activity.findViewById<Toolbar>(R.id.Toolbar) ?: return
        val stale = toolbar.findViewWithTag<View>(VIEW_TAG)
        if (stale != null) toolbar.removeView(stale) else savedTitle = toolbar.title
        currentOwner = owner
        toolbar.title = ""
        val view = ComposeView(activity).apply {
            tag = VIEW_TAG
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme(
                    colorScheme = winlatorColorScheme(WinlatorThemeManager.currentTheme()),
                    typography = WinlatorTypography,
                    shapes = WinlatorShapes
                ) {
                    ToolbarFilterRow(filterName, storeMask, showUninstalled, changeStores)
                }
            }
        }
        toolbar.addView(
            view,
            Toolbar.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.START or Gravity.CENTER_VERTICAL
            )
        )
    }

    @JvmStatic
    @JvmOverloads
    fun remove(activity: MainActivity, owner: Any? = null) {
        if (owner != null && owner !== currentOwner) return
        val toolbar = activity.findViewById<Toolbar>(R.id.Toolbar) ?: return
        val view = toolbar.findViewWithTag<View>(VIEW_TAG) ?: return
        toolbar.removeView(view)
        currentOwner = null
        if (toolbar.title.isNullOrEmpty()) toolbar.title = savedTitle
        savedTitle = null
    }
}

@Composable
private fun ToolbarFilterRow(
    filterName: MutableState<String>,
    storeMask: MutableState<Int>,
    showUninstalled: MutableState<Boolean>,
    changeStores: (Int) -> Unit
) {
    val current by filterName
    val mask by storeMask
    var expanded by remember { mutableStateOf(false) }
    val favoritesSelected = current == LibraryFilter.Favorites.name
    val recentSelected = current == LibraryFilter.Recent.name

    Row(verticalAlignment = Alignment.CenterVertically) {
        ToolbarFilterButton(
            selected = favoritesSelected,
            label = "Favorites",
            icon = if (favoritesSelected) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder
        ) {
            filterName.value = if (favoritesSelected) LibraryFilter.All.name else LibraryFilter.Favorites.name
        }
        ToolbarFilterButton(
            selected = recentSelected,
            label = "Recent",
            icon = Icons.Outlined.History
        ) {
            filterName.value = if (recentSelected) LibraryFilter.All.name else LibraryFilter.Recent.name
        }
        Box {
            ToolbarFilterButton(
                selected = mask != 15,
                label = uiStr(R.string.steam_ui_stores),
                icon = Icons.Outlined.Storefront
            ) { expanded = true }
            LibraryStoresDropdown(expanded, { expanded = false }, mask, changeStores, showUninstalled)
        }
    }
}

@Composable
internal fun LibraryStoresDropdown(
    expanded: Boolean,
    onDismiss: () -> Unit,
    mask: Int,
    changeStores: (Int) -> Unit,
    showUninstalled: MutableState<Boolean>
) {
    val context = LocalContext.current
    DropdownMenu(expanded, onDismiss) {
        DropdownMenuItem(
            text = { Text(uiStr(R.string.gog_all_stores)) },
            leadingIcon = { Checkbox(mask == 15, null) },
            onClick = { changeStores(if (mask == 15) 0 else 15) }
        )
        listOf(1 to uiStr(R.string.gog_local_games), 2 to "Steam", 4 to "GOG", 8 to "itch.io").forEach { (bit, name) ->
            DropdownMenuItem(
                text = { Text(name) },
                leadingIcon = { Checkbox(mask and bit != 0, null) },
                onClick = { changeStores(mask xor bit) }
            )
        }
        HorizontalDivider()
        DropdownMenuItem(
            text = { Text(uiStr(R.string.library_show_uninstalled)) },
            leadingIcon = { Checkbox(showUninstalled.value, null) },
            onClick = {
                showUninstalled.value = !showUninstalled.value
                context.getSharedPreferences("library_compose_state", 0).edit()
                    .putBoolean("show-uninstalled", showUninstalled.value).apply()
            }
        )
        DropdownMenuItem(
            text = { Text(uiStr(R.string.gog_manage_stores)) },
            onClick = {
                onDismiss()
                context.startActivity(Intent(context, com.winlator.cmod.steam.StoresActivity::class.java))
            }
        )
    }
}

@Composable
private fun ToolbarFilterButton(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(icon, label)
    }
}

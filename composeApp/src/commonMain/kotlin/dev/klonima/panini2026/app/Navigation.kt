package dev.klonima.panini2026.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.klonima.panini2026.app.resources.Res
import dev.klonima.panini2026.app.resources.nav_album
import dev.klonima.panini2026.app.resources.nav_album_cd
import dev.klonima.panini2026.app.resources.nav_compare
import dev.klonima.panini2026.app.resources.nav_compare_cd
import dev.klonima.panini2026.app.resources.nav_duplicates
import dev.klonima.panini2026.app.resources.nav_duplicates_cd
import dev.klonima.panini2026.app.resources.nav_friends
import dev.klonima.panini2026.app.resources.nav_friends_cd
import dev.klonima.panini2026.feature.album.presentation.AlbumScreen
import dev.klonima.panini2026.feature.album.presentation.AlbumStore
import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.compare.presentation.mvi.CompareStore
import dev.klonima.panini2026.feature.compare.presentation.ui.CompareScreen
import dev.klonima.panini2026.feature.duplicates.presentation.DuplicatesScreen
import dev.klonima.panini2026.feature.duplicates.presentation.DuplicatesStore
import dev.klonima.panini2026.feature.friends.presentation.FriendsScreen
import dev.klonima.panini2026.feature.friends.presentation.FriendsStore
import kotlin.reflect.KClass
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.getKoin
import org.koin.core.parameter.parametersOf

@Serializable data object AlbumRoute
@Serializable data object DuplicatesRoute
@Serializable data object FriendsRoute
@Serializable data object CompareRoute

/**
 * Resource-id references for each top-level tab. We resolve them inside the
 * Composable scope (which `stringResource` requires) — keeping the destination
 * list itself outside the Composable so it doesn't allocate per recomposition.
 */
private data class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val labelRes: StringResource,
    val contentDescriptionRes: StringResource,
    val icon: ImageVector,
)

private val topLevelDestinations: List<TopLevelDestination> = listOf(
    TopLevelDestination(AlbumRoute, AlbumRoute::class, Res.string.nav_album, Res.string.nav_album_cd, Icons.Filled.Bookmark),
    TopLevelDestination(DuplicatesRoute, DuplicatesRoute::class, Res.string.nav_duplicates, Res.string.nav_duplicates_cd, Icons.Filled.ContentCopy),
    TopLevelDestination(FriendsRoute, FriendsRoute::class, Res.string.nav_friends, Res.string.nav_friends_cd, Icons.Filled.People),
    TopLevelDestination(CompareRoute, CompareRoute::class, Res.string.nav_compare, Res.string.nav_compare_cd, Icons.Filled.SwapHoriz),
)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                topLevelDestinations.forEach { dest ->
                    val selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute(dest.routeClass) } == true
                    val label = stringResource(dest.labelRes)
                    val cd = stringResource(dest.contentDescriptionRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(AlbumRoute) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = cd) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AlbumRoute,
            modifier = Modifier.padding(padding),
        ) {
            composable<AlbumRoute> { AlbumDestination() }
            composable<DuplicatesRoute> { DuplicatesDestination() }
            composable<FriendsRoute> { FriendsDestination() }
            composable<CompareRoute> { CompareDestination() }
        }
    }
}

@Composable
private fun AlbumDestination() {
    val scope = rememberCoroutineScope()
    val koin = getKoin()
    val store = remember(scope) { koin.get<AlbumStore> { parametersOf(scope) } }
    val state by store.state.collectAsState()
    AlbumScreen(state = state, onIntent = store::dispatch)
}

@Composable
private fun DuplicatesDestination() {
    val scope = rememberCoroutineScope()
    val koin = getKoin()
    val store = remember(scope) { koin.get<DuplicatesStore> { parametersOf(scope) } }
    val state by store.state.collectAsState()
    DuplicatesScreen(state = state, onIntent = store::dispatch)
}

@Composable
private fun FriendsDestination() {
    val scope = rememberCoroutineScope()
    val koin = getKoin()
    val store = remember(scope) { koin.get<FriendsStore> { parametersOf(scope) } }
    FriendsScreen(store)
}

@Composable
private fun CompareDestination() {
    val scope = rememberCoroutineScope()
    val koin = getKoin()
    val store = remember(scope) {
        // Sync read from Firebase Auth's local cache. Subscribing to
        // currentUser here (via runBlocking + first) would deadlock with
        // Firebase's Main-thread callbacks. App.kt's gate guarantees we reach
        // Compare only after sign-in.
        val auth = koin.get<AuthApi>()
        val uid = auth.currentUserIdOrNull()
            ?: error("CompareDestination opened before sign-in")
        koin.get<CompareStore> { parametersOf(uid, scope) }
    }
    val state by store.state.collectAsState()
    CompareScreen(state = state, onIntent = store::dispatch)
}

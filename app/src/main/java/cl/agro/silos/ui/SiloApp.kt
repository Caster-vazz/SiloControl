package cl.agro.silos.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.agro.silos.AppContainer
import cl.agro.silos.data.Role
import cl.agro.silos.device.RequestNotificationPermission
import cl.agro.silos.network.SessionToken
import cl.agro.silos.ui.alerts.AlertsScreen
import cl.agro.silos.ui.alerts.AlertsViewModel
import cl.agro.silos.ui.login.LoginScreen
import cl.agro.silos.ui.login.LoginViewModel
import cl.agro.silos.ui.movement.MovementScreen
import cl.agro.silos.ui.movement.MovementViewModel
import cl.agro.silos.ui.silos.NewSiloScreen
import cl.agro.silos.ui.silos.NewSiloViewModel
import cl.agro.silos.ui.silos.SiloDetailScreen
import cl.agro.silos.ui.silos.SiloDetailViewModel
import cl.agro.silos.ui.silos.SilosScreen
import cl.agro.silos.ui.silos.SilosViewModel
import cl.agro.silos.ui.summary.SummaryScreen
import cl.agro.silos.ui.summary.SummaryViewModel

object Routes {
    const val LOGIN = "login"
    const val SILOS = "silos"
    const val ALERTS = "alerts"
    const val SUMMARY = "summary"
    const val DETAIL = "silo/{id}"
    const val MOVEMENT = "movement/{id}"
    const val NEW_SILO = "newsilo"
    const val EDIT_SILO = "editsilo/{id}"

    fun detail(id: Long) = "silo/$id"
    fun movement(id: Long) = "movement/$id"
    fun edit(id: Long) = "editsilo/$id"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

/** Cada perfil ve solo las secciones que le corresponden según el caso. */
private fun tabsFor(role: Role): List<Tab> = when (role) {
    Role.OPERARIO -> listOf(Tab(Routes.SILOS, "Silos", Icons.Default.Storage))
    Role.SUPERVISOR -> listOf(
        Tab(Routes.SILOS, "Silos", Icons.Default.Storage),
        Tab(Routes.ALERTS, "Alertas", Icons.Default.Notifications),
        Tab(Routes.SUMMARY, "Resumen", Icons.Default.BarChart)
    )
    Role.JEFATURA -> listOf(
        Tab(Routes.SUMMARY, "Resumen", Icons.Default.BarChart),
        Tab(Routes.SILOS, "Silos", Icons.Default.Storage)
    )
    Role.CLIENTE -> listOf(Tab(Routes.SILOS, "Silos", Icons.Default.Storage))
}

private fun homeFor(role: Role) = tabsFor(role).first().route

private fun titleFor(route: String?) = when (route) {
    Routes.SILOS -> "Silos"
    Routes.ALERTS -> "Alertas"
    Routes.SUMMARY -> "Resumen"
    Routes.DETAIL -> "Detalle del silo"
    Routes.MOVEMENT -> "Registrar movimiento"
    Routes.NEW_SILO -> "Nuevo silo"
    Routes.EDIT_SILO -> "Editar silo"
    else -> "SiloControl"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiloApp(
    container: AppContainer,
    pendingSiloId: Long?,
    onPendingConsumed: () -> Unit
) {
    val nav = rememberNavController()
    var user by remember { mutableStateOf(container.session.load()) }
    val startDestination = remember { container.session.load()?.let { homeFor(it.role) } ?: Routes.LOGIN }

    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val unread by container.repository.unreadCount.collectAsStateWithLifecycle(initialValue = 0)

    val role = user?.role
    // Estado estable para leer el perfil dentro del NavHost sin reconstruir el grafo.
    val roleState = rememberUpdatedState(role)
    val tabs = role?.let { tabsFor(it) }.orEmpty()
    val isTab = tabs.any { it.route == route }

    RequestNotificationPermission(enabled = user != null)

    // Al tocar una notificación se abre directamente el silo afectado.
    LaunchedEffect(pendingSiloId, user) {
        if (pendingSiloId != null && user != null) {
            nav.navigate(Routes.detail(pendingSiloId))
            onPendingConsumed()
        }
    }

    Scaffold(
        topBar = {
            if (user != null && route != Routes.LOGIN) {
                TopAppBar(
                    title = { Text(titleFor(route)) },
                    navigationIcon = {
                        if (!isTab) {
                            IconButton(onClick = { nav.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            container.session.clear()
                            SessionToken.jwt = null
                            user = null
                            nav.navigate(Routes.LOGIN) {
                                popUpTo(nav.graph.findStartDestination().id) { inclusive = true }
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (isTab && tabs.size > 1) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                BadgedBox(badge = {
                                    if (tab.route == Routes.ALERTS && unread > 0) Badge { Text("$unread") }
                                }) { Icon(tab.icon, contentDescription = tab.label) }
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = startDestination,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(tween(250)) + slideInHorizontally(tween(250)) { it / 8 } },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(250)) },
            popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(250)) { it / 8 } }
        ) {
            composable(Routes.LOGIN) {
                val vm = viewModel<LoginViewModel>(
                    factory = vmFactory { LoginViewModel(container.auth, container.session) }
                )
                LoginScreen(vm, onLoggedIn = { loggedIn ->
                    user = loggedIn
                    nav.navigate(homeFor(loggedIn.role)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                })
            }

            composable(Routes.SILOS) {
                val vm = viewModel<SilosViewModel>(factory = vmFactory { SilosViewModel(container.repository) })
                SilosScreen(
                    vm = vm,
                    canCreate = roleState.value == Role.SUPERVISOR,
                    onSiloClick = { nav.navigate(Routes.detail(it)) },
                    onNewSilo = { nav.navigate(Routes.NEW_SILO) }
                )
            }

            composable(Routes.ALERTS) {
                val vm = viewModel<AlertsViewModel>(factory = vmFactory { AlertsViewModel(container.repository) })
                AlertsScreen(vm, onAlertClick = { nav.navigate(Routes.detail(it)) })
            }

            composable(Routes.SUMMARY) {
                val vm = viewModel<SummaryViewModel>(factory = vmFactory { SummaryViewModel(container.repository) })
                SummaryScreen(vm)
            }

            composable(Routes.DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm = viewModel<SiloDetailViewModel>(
                    key = "detail-$id",
                    factory = vmFactory { SiloDetailViewModel(id, container.repository, container.weather) }
                )
                SiloDetailScreen(
                    vm = vm,
                    canRegister = roleState.value == Role.OPERARIO || roleState.value == Role.SUPERVISOR,
                    canEdit = roleState.value == Role.SUPERVISOR,
                    onRegister = { nav.navigate(Routes.movement(id)) },
                    onEdit = { nav.navigate(Routes.edit(id)) },
                    onDeleted = { nav.popBackStack() }
                )
            }

            composable(Routes.MOVEMENT, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm = viewModel<MovementViewModel>(
                    key = "movement-$id",
                    factory = vmFactory { MovementViewModel(id, container.repository) }
                )
                MovementScreen(vm, onSaved = { nav.popBackStack() })
            }

            composable(Routes.NEW_SILO) {
                val vm = viewModel<NewSiloViewModel>(factory = vmFactory { NewSiloViewModel(container.repository) })
                NewSiloScreen(vm, onSaved = { nav.popBackStack() })
            }

            composable(Routes.EDIT_SILO, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val vm = viewModel<NewSiloViewModel>(
                    key = "edit-$id",
                    factory = vmFactory { NewSiloViewModel(container.repository, id) }
                )
                NewSiloScreen(vm, onSaved = { nav.popBackStack() })
            }
        }
    }
}
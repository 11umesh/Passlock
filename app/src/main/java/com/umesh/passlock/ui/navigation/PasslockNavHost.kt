package com.umesh.passlock.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.umesh.passlock.PasslockApplication
import com.umesh.passlock.ui.ViewModelFactory
import com.umesh.passlock.ui.entry.EntryDetailScreen
import com.umesh.passlock.ui.entry.EntryFormScreen
import com.umesh.passlock.ui.entry.EntryViewModel
import com.umesh.passlock.ui.home.HomeScreen
import com.umesh.passlock.ui.home.HomeViewModel
import com.umesh.passlock.ui.lock.LockScreen
import com.umesh.passlock.ui.lock.LockViewModel
import com.umesh.passlock.ui.privacy.PrivacyScreen

@Composable
fun PasslockNavHost(navController: NavHostController) {
  val app = LocalContext.current.applicationContext as PasslockApplication
  val factory = ViewModelFactory(app.passwordRepository)

  NavHost(navController = navController, startDestination = NavRoutes.LOCK) {
    composable(NavRoutes.LOCK) {
      val viewModel: LockViewModel = viewModel(factory = factory)
      LockScreen(
          viewModel = viewModel,
          onUnlocked = {
            navController.navigate(NavRoutes.HOME) {
              popUpTo(NavRoutes.LOCK) { inclusive = true }
            }
          },
      )
    }

    composable(NavRoutes.HOME) {
      val viewModel: HomeViewModel = viewModel(factory = factory)
      HomeScreen(
          viewModel = viewModel,
          onAddEntry = { navController.navigate(NavRoutes.ENTRY_ADD) },
          onEntryClick = { id -> navController.navigate(NavRoutes.entryDetail(id)) },
          onPrivacyClick = { navController.navigate(NavRoutes.PRIVACY) },
          onLock = {
            app.passwordRepository.lock()
            navController.navigate(NavRoutes.LOCK) {
              popUpTo(NavRoutes.HOME) { inclusive = true }
            }
          },
      )
    }

    composable(NavRoutes.PRIVACY) {
      PrivacyScreen(onBack = { navController.popBackStack() })
    }

    composable(NavRoutes.ENTRY_ADD) {
      val viewModel: EntryViewModel = viewModel(factory = factory)
      EntryFormScreen(
          viewModel = viewModel,
          isEditMode = false,
          entryId = null,
          onBack = { navController.popBackStack() },
          onSaved = { navController.popBackStack() },
      )
    }

    composable(
        route = NavRoutes.ENTRY_EDIT,
        arguments = listOf(navArgument("entryId") { type = NavType.LongType }),
    ) { backStackEntry ->
      val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
      val viewModel: EntryViewModel = viewModel(factory = factory)
      EntryFormScreen(
          viewModel = viewModel,
          isEditMode = true,
          entryId = entryId,
          onBack = { navController.popBackStack() },
          onSaved = { navController.popBackStack() },
      )
    }

    composable(
        route = NavRoutes.ENTRY_DETAIL,
        arguments = listOf(navArgument("entryId") { type = NavType.LongType }),
    ) { backStackEntry ->
      val entryId = backStackEntry.arguments?.getLong("entryId") ?: return@composable
      val viewModel: EntryViewModel = viewModel(factory = factory)
      EntryDetailScreen(
          viewModel = viewModel,
          entryId = entryId,
          onBack = { navController.popBackStack() },
          onEdit = { id -> navController.navigate(NavRoutes.entryEdit(id)) },
          onDeleted = {
            navController.popBackStack(NavRoutes.HOME, inclusive = false)
          },
      )
    }
  }
}

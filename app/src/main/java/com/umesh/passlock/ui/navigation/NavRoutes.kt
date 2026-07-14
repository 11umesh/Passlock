package com.umesh.passlock.ui.navigation

object NavRoutes {
  const val LOCK = "lock"
  const val HOME = "home"
  const val PRIVACY = "privacy"
  const val ENTRY_ADD = "entry/add"
  const val ENTRY_EDIT = "entry/edit/{entryId}"
  const val ENTRY_DETAIL = "entry/detail/{entryId}"

  fun entryEdit(entryId: Long) = "entry/edit/$entryId"

  fun entryDetail(entryId: Long) = "entry/detail/$entryId"
}

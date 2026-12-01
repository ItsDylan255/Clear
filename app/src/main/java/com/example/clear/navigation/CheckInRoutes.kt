package com.example.clear.navigation

/** Routen innerhalb des Check-In-Bereichs. */
object CheckInRoutes {
    const val START = "check_in_start"
    const val FLOW = "check_in_flow/{parts}"
    const val CATEGORY = "check_in_category/{id}"

    fun category(id: String) = "check_in_category/$id"

    /** Check-in mit den Teilen als Ziffern, z. B. "123" (alles) oder "2" (nur Teil 2). */
    fun flow(parts: String) = "check_in_flow/$parts"
}

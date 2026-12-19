package com.composemediafeed.core.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavigatorTest {
    private val tabs = listOf<NavKey>(HomeKey, FriendsKey, ProfileKey)
    private val navigator = Navigator(tabs, mutableStateOf(0), tabs.map { mutableListOf<NavKey>(it) })

    @Test
    fun `cada pestaña conserva su pila`() {
        navigator.navigate(CreatorKey("nora"))
        navigator.navigate(ProfileKey)
        assertEquals(ProfileKey, navigator.current)
        navigator.navigate(HomeKey)
        assertEquals(CreatorKey("nora"), navigator.current)
    }

    @Test
    fun `pulsar la pestaña activa vuelve a su raiz`() {
        navigator.navigate(CreatorKey("nora"))
        navigator.navigate(HomeKey)
        assertEquals(HomeKey, navigator.current)
        assertTrue(navigator.isAtTabRoot)
    }

    @Test
    fun `retroceder pasa por la primera pestaña antes de salir`() {
        navigator.navigate(ProfileKey)
        navigator.navigate(SettingsKey)
        assertTrue(navigator.back())
        assertEquals(ProfileKey, navigator.current)
        assertTrue(navigator.back())
        assertEquals(HomeKey, navigator.current)
        assertFalse(navigator.back())
    }

    @Test
    fun `no apila dos veces el mismo destino`() {
        repeat(2) { navigator.navigate(CreatorKey("nora")) }
        navigator.back()
        assertTrue(navigator.isAtTabRoot)
    }
}

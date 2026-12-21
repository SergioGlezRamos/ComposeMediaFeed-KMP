package com.composemediafeed.feature.auth

import com.composemediafeed.core.model.Session
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CredentialsTest {
    @Test
    fun `valida correos`() {
        listOf("ana@correo.es", "a.b+c@sub.dominio.com", " ana@correo.es ").forEach { assertTrue(isValidEmail(it), it) }
        listOf("", "ana", "ana@", "@correo.es", "ana@correo", "ana@correo..es", "a b@c.es").forEach { assertFalse(isValidEmail(it), it) }
    }

    @Test
    fun `exige letras y numeros en la contraseña`() {
        assertTrue(isValidPassword("abcdefg1"))
        listOf("abc1", "abcdefgh", "12345678").forEach { assertFalse(isValidPassword(it), it) }
    }

    @Test
    fun `valida telefonos con prefijo y separadores`() {
        listOf("612345678", "+34 612 345 678", "612-345-678").forEach { assertTrue(isValidPhone(it), it) }
        listOf("", "12345678", "61234567a", "1234567890123456", "612+345678").forEach { assertFalse(isValidPhone(it), it) }
    }

    @Test
    fun `deriva el perfil de los datos de acceso`() {
        assertEquals(Session("Ana Lopez", "@ana.lopez"), sessionFromEmail("Ana.Lopez+demo@correo.es"))
        assertEquals(Session("Usuario 5678", "@usuario5678"), sessionFromPhone("+34 612 345 678"))
    }
}

package org.insbaixcamp.fitnessappb

import org.insbaixcamp.fitnessappb.utils.CalculadoraIMC
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraIMCUnitTest {

    @Test
    fun calcularIMC_pes70Alcada170_retorna2422() {
        val resultat = CalculadoraIMC.calcularIMC(70.0, 170)
        assertEquals(24.22, resultat, 0.01)
    }

    @Test
    fun calcularIMC_pes85Alcada180_retorna2623() {
        val resultat = CalculadoraIMC.calcularIMC(85.0, 180)
        assertEquals(26.23, resultat, 0.01)
    }

    @Test
    fun calcularIMC_pes0_retorna0() {
        val resultat = CalculadoraIMC.calcularIMC(0.0, 170)
        assertEquals(0.0, resultat, 0.001)
    }

    @Test
    fun calcularIMC_alcada0_retorna0() {
        val resultat = CalculadoraIMC.calcularIMC(70.0, 0)
        assertEquals(0.0, resultat, 0.001)
    }

    @Test
    fun calcularIMC_pesNegatiu_retorna0() {
        val resultat = CalculadoraIMC.calcularIMC(-70.0, 170)
        assertEquals(0.0, resultat, 0.001)
    }

    @Test
    fun calcularIMC_alcadaNegativa_retorna0() {
        val resultat = CalculadoraIMC.calcularIMC(70.0, -170)
        assertEquals(0.0, resultat, 0.001)
    }
}
package fr.pilmil.sillon

import fr.pilmil.sillon.engine.PhotoDiagnosis
import fr.pilmil.sillon.engine.PhotoModelSpec
import fr.pilmil.sillon.engine.PhotoVerdict
import fr.pilmil.sillon.model.BotanicalFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoFusionEdgeCasesTest {

    private val spec = PhotoModelSpec(
        format = 1,
        input = PhotoModelSpec.Input(288, 288),
        classes = listOf(
            PhotoModelSpec.ModelClass("sain", null),
            PhotoModelSpec.ModelClass("mildiou", "mildiou"),
            PhotoModelSpec.ModelClass("oidium", "oidium"),
            PhotoModelSpec.ModelClass("hors_sujet", null),
        ),
        threshold = 0.65f,
    )

    @Test
    fun twoViewFusionResolvesUncertaintyWhenBothViewsAgree() {
        // Vue 1 seule : mildiou à 0.58 (< 0.65 -> Unsure)
        val view1 = floatArrayOf(0.20f, 0.58f, 0.12f, 0.10f)
        assertTrue(PhotoDiagnosis.interpret(view1, spec) is PhotoVerdict.Unsure)

        // Vue 2 (revers de feuille) : mildiou à 0.78 -> moyenne 0.68 >= 0.65 -> Disease("mildiou")
        val view2 = floatArrayOf(0.08f, 0.78f, 0.08f, 0.06f)
        val fused = PhotoDiagnosis.fuseAndInterpret(listOf(view1, view2), spec, BotanicalFamily.SOLANACEAE)
        assertTrue(fused is PhotoVerdict.Disease)
        assertEquals("mildiou", (fused as PhotoVerdict.Disease).catalogId)
    }

    @Test
    fun twoViewFusionAppliesHostPriorAfterAveraging() {
        // Sur une Brassicacée (chou), mildiou a une plausibilité de 0.05 -> rétrogradé par l'a priori
        val view1 = floatArrayOf(0.15f, 0.60f, 0.20f, 0.05f)
        val view2 = floatArrayOf(0.15f, 0.50f, 0.30f, 0.05f)
        val fused = PhotoDiagnosis.fuseAndInterpret(listOf(view1, view2), spec, BotanicalFamily.BRASSICACEAE)
        assertTrue(fused !is PhotoVerdict.Disease || (fused as PhotoVerdict.Disease).catalogId != "mildiou")
    }
}

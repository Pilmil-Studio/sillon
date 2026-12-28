package fr.pilmil.sillon

import fr.pilmil.sillon.data.DiseaseCatalog
import fr.pilmil.sillon.engine.AbioticSymptomHint
import fr.pilmil.sillon.engine.ConfidenceTier
import fr.pilmil.sillon.engine.PhotoDiagnosis
import fr.pilmil.sillon.engine.PhotoModelSpec
import fr.pilmil.sillon.engine.PhotoVerdict
import fr.pilmil.sillon.engine.SubstrateMoisture
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoDiagnosisTest {

    // Même forme que le JSON produit par tools/ml/train_sillon.py.
    private val spec = PhotoModelSpec.parse(
        """
        {
          "format": 1, "created": "2026-11-08",
          "input": {"width": 224, "height": 224, "channels": 3, "order": "RGB", "range": [0, 255], "layout": "NHWC"},
          "output": "probabilities",
          "classes": [
            {"label": "sain", "catalogId": null},
            {"label": "mildiou", "catalogId": "mildiou"},
            {"label": "oidium", "catalogId": "oidium"},
            {"label": "alternariose", "catalogId": "alternariose"},
            {"label": "autre", "catalogId": null}
          ],
          "temperature": 1.4, "threshold": 0.7, "metrics": {}, "synthetic": false
        }
        """.trimIndent(),
    )

    @Test
    fun everyModelClassPointsToAnExistingSheet() {
        spec.classes.mapNotNull { it.catalogId }.forEach { assertNotNull("Fiche manquante : $it", DiseaseCatalog.getById(it)) }
    }

    @Test
    fun pixelsBecomeRgbFloatsInModelOrder() {
        val input = PhotoDiagnosis.toInput(intArrayOf(0xFF102030.toInt(), 0xFFFFFFFF.toInt()), 2, 1)
        assertArrayEquals(floatArrayOf(16f, 32f, 48f, 255f, 255f, 255f), input, 0f)
    }

    @Test
    fun confidentDiseaseOpensItsSheet() {
        val verdict = PhotoDiagnosis.interpret(floatArrayOf(0.05f, 0.8f, 0.05f, 0.05f, 0.05f), spec)
        assertEquals(PhotoVerdict.Disease("mildiou", 0.8f), verdict)
    }

    @Test
    fun confidentHealthyLeaf() {
        assertTrue(PhotoDiagnosis.interpret(floatArrayOf(0.9f, 0.03f, 0.03f, 0.02f, 0.02f), spec) is PhotoVerdict.Healthy)
    }

    @Test
    fun belowThresholdGivesLeadsInsteadOfAnAnswer() {
        val verdict = PhotoDiagnosis.interpret(floatArrayOf(0.1f, 0.45f, 0.05f, 0.35f, 0.05f), spec)
        assertEquals(PhotoVerdict.Unsure(listOf("mildiou" to 0.45f, "alternariose" to 0.35f), 0.45f), verdict)
    }

    @Test
    fun uncertainHealthyLeafDoesNotPromoteTheRunnerUpDisease() {
        val verdict = PhotoDiagnosis.interpret(floatArrayOf(0.45f, 0.4f, 0.05f, 0.05f, 0.05f), spec)
        assertEquals(PhotoVerdict.Unsure(emptyList(), 0.45f, healthyPossible = true), verdict)
    }

    @Test
    fun healthyCanRemainPossibleAlongsideADiseaseLead() {
        val verdict = PhotoDiagnosis.interpret(floatArrayOf(0.35f, 0.5f, 0.05f, 0.05f, 0.05f), spec)
        assertEquals(PhotoVerdict.Unsure(listOf("mildiou" to 0.5f), 0.5f, healthyPossible = true), verdict)
    }

    @Test
    fun unknownOrOffTopicPhotoDoesNotPromoteTheRunnerUpDisease() {
        val probabilities = floatArrayOf(0.1f, 0.35f, 0f, 0f, 0.55f)
        val offTopicSpec = spec.copy(classes = spec.classes.dropLast(1) + PhotoModelSpec.ModelClass("hors_sujet"))
        for (description in listOf(spec, offTopicSpec)) {
            assertEquals(PhotoVerdict.Unsure(emptyList(), 0.55f), PhotoDiagnosis.interpret(probabilities, description))
        }
    }

    @Test
    fun otherProblemNeverPretendsToKnow() {
        val verdict = PhotoDiagnosis.interpret(floatArrayOf(0.02f, 0.03f, 0.02f, 0.03f, 0.9f), spec)
        assertEquals(PhotoVerdict.Unsure(emptyList(), 0.9f), verdict)
    }

    @Test
    fun abioticTriageDisambiguatesWateringAndLightIssues() {
        // Feuilles molles + terreau sec -> manque d'eau
        val dryWilted = PhotoDiagnosis.resolveAbioticTriage(
            moisture = SubstrateMoisture.DRY,
            hint = AbioticSymptomHint.WILTED_OR_DROOPING,
        )
        assertEquals(listOf("manque_eau"), dryWilted)
        assertNotNull(DiseaseCatalog.getById("manque_eau"))

        // Feuilles molles + terreau détrempé -> asphyxie racinaire (excès d'eau)
        val wetWilted = PhotoDiagnosis.resolveAbioticTriage(
            moisture = SubstrateMoisture.WATERLOGGED,
            hint = AbioticSymptomHint.WILTED_OR_DROOPING,
        )
        assertEquals(listOf("exces_eau_racines"), wetWilted)
        assertNotNull(DiseaseCatalog.getById("exces_eau_racines"))

        // Tiges longues et pâles -> étiolement
        val stretched = PhotoDiagnosis.resolveAbioticTriage(
            moisture = SubstrateMoisture.MOIST,
            hint = AbioticSymptomHint.STRETCHED_PALE_STEMS,
        )
        assertEquals(listOf("etiolement"), stretched)
        assertNotNull(DiseaseCatalog.getById("etiolement"))

        // Moucherons sur terreau -> moucherons_terreau
        val gnats = PhotoDiagnosis.resolveAbioticTriage(
            moisture = SubstrateMoisture.MOIST,
            hint = AbioticSymptomHint.GNATS_FROM_SOIL,
        )
        assertEquals(listOf("moucherons_terreau"), gnats)
        assertNotNull(DiseaseCatalog.getById("moucherons_terreau"))

        // Fines toiles / piquetage -> tétranyques
        val mites = PhotoDiagnosis.resolveAbioticTriage(
            moisture = null,
            hint = AbioticSymptomHint.TINY_WEBS_OR_SPECKS,
        )
        assertEquals(listOf("tetranyques"), mites)
        assertNotNull(DiseaseCatalog.getById("tetranyques"))

        // Feuilles molles + terreau frais -> aucune piste d’arrosage étayée
        val moistWilted = PhotoDiagnosis.resolveAbioticTriage(
            moisture = SubstrateMoisture.MOIST,
            hint = AbioticSymptomHint.WILTED_OR_DROOPING,
        )
        assertEquals(emptyList<String>(), moistWilted)
    }

    @Test
    fun substrateAloneDoesNotSuggestAProblem() {
        for (moisture in SubstrateMoisture.entries) {
            assertEquals(emptyList<String>(), PhotoDiagnosis.resolveAbioticTriage(moisture, null))
        }
    }

    @Test
    fun exactThresholdAndValidationErrors() {
        val atThreshold = PhotoDiagnosis.interpret(floatArrayOf(0.05f, 0.7f, 0.1f, 0.1f, 0.05f), spec)
        assertEquals(PhotoVerdict.Disease("mildiou", 0.7f), atThreshold)

        assertTrue(
            runCatching { PhotoDiagnosis.toInput(intArrayOf(1, 2), 2, 2) }.exceptionOrNull() is IllegalArgumentException,
        )
        assertTrue(
            runCatching { PhotoDiagnosis.interpret(floatArrayOf(0.5f, 0.5f), spec) }.exceptionOrNull() is IllegalArgumentException,
        )
    }

    @Test
    fun flipHorizontalMirrorsEachRowIndependently() {
        val pixels = intArrayOf(1, 2, 3, 4, 5, 6)
        assertArrayEquals(intArrayOf(3, 2, 1, 6, 5, 4), PhotoDiagnosis.flipHorizontal(pixels, 3, 2))
    }

    @Test
    fun averageProbabilitiesCombinesMultipleViews() {
        val avg = PhotoDiagnosis.averageProbabilities(
            listOf(
                floatArrayOf(0.2f, 0.6f, 0.2f),
                floatArrayOf(0.1f, 0.8f, 0.1f),
            ),
        )
        assertArrayEquals(floatArrayOf(0.15f, 0.70f, 0.15f), avg, 1e-5f)
    }

    @Test
    fun leafSpotCombinedConfidenceHighlightsMildiouPlusAlternariose() {
        val combined = PhotoDiagnosis.leafSpotCombinedConfidence(
            listOf("mildiou" to 0.40f, "alternariose" to 0.35f),
        )
        assertEquals(0.75f, combined ?: 0f, 1e-5f)

        val tooLow = PhotoDiagnosis.leafSpotCombinedConfidence(
            listOf("mildiou" to 0.25f, "alternariose" to 0.20f),
        )
        assertEquals(null, tooLow)

        val unrelated = PhotoDiagnosis.leafSpotCombinedConfidence(
            listOf("oidium" to 0.45f, "rouille" to 0.35f),
        )
        assertEquals(null, unrelated)
    }

    @Test
    fun confidenceTierBounds() {
        val t = 0.65f
        assertEquals(ConfidenceTier.PROBABLE, PhotoDiagnosis.confidenceTier(1f, t))
        assertEquals(ConfidenceTier.PROBABLE, PhotoDiagnosis.confidenceTier(0.65f, t))
        assertEquals(ConfidenceTier.POSSIBLE, PhotoDiagnosis.confidenceTier(0.6499f, t))
        assertEquals(ConfidenceTier.POSSIBLE, PhotoDiagnosis.confidenceTier(0.20f, t))
        assertEquals(ConfidenceTier.UNSURE, PhotoDiagnosis.confidenceTier(0.1999f, t))
        assertEquals(ConfidenceTier.UNSURE, PhotoDiagnosis.confidenceTier(0f, t))
    }
}

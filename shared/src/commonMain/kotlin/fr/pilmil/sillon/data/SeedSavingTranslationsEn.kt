package fr.pilmil.sillon.data

import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.PollinationType
import fr.pilmil.sillon.model.SeedSavingProfile

internal data class SeedSavingText(
    val harvestStage: String,
    val extractionMethod: String,
    val storageTip: String,
)

internal val VEGETATIVE_PROFILE_EN = SeedSavingText(
    harvestStage = "Select healthy, vigorous plants (free of viruses or rot) to collect tubers, cloves, crown divisions or cuttings.",
    extractionMethod = "Clean gently without bruising, cure out of direct sun, then store in a cool, airy, frost-free space until next planting.",
    storageTip = "Replant the following season (1 year).",
)

internal val SEED_PROFILE_EN: Map<String, SeedSavingText> = mapOf(
    "tomate" to SeedSavingText(
        harvestStage = "Fully ripe, healthy, true-to-type fruits harvested mid-season from the strongest plants.",
        extractionMethod = "Squeeze pulp and seeds into a jar with a splash of water for 2 to 4 days (light fermentation removes the germination inhibitor gel), rinse clean and dry on a coffee filter.",
        storageTip = "Airtight jar in a cool, dry, dark place (4 years average viability).",
    ),
    "tomate_cerise" to SeedSavingText(
        harvestStage = "Fully ripe clusters from a vigorous, disease-free plant.",
        extractionMethod = "Ferment 2 to 3 days in a little water, rinse by decanting (viable seeds sink) and dry in the shade.",
        storageTip = "Paper packet inside a sealed glass jar in a cool place (4 years).",
    ),
    "aubergine" to SeedSavingText(
        harvestStage = "Let the fruit grow past eating maturity until it turns dull yellow or brown and loses its gloss.",
        extractionMethod = "Grate or pulse the flesh with water, wash and keep the heavy seeds at the bottom, then dry thoroughly.",
        storageTip = "Cool, dry, dark storage (4 years).",
    ),
    "poivron" to SeedSavingText(
        harvestStage = "Wait for full color change on the fruit (deep red, yellow or orange).",
        extractionMethod = "Extract seeds dry onto a screen or paper towel; avoid growing hot peppers right next to sweet peppers.",
        storageTip = "Short shelf life (2 years): resow regularly or store in an airtight jar in the fridge.",
    ),
    "piment" to SeedSavingText(
        harvestStage = "Fully colored and slightly wrinkled pods on the plant.",
        extractionMethod = "Wear gloves, open the pods and air-dry the seeds in the shade for 1 to 2 weeks.",
        storageTip = "Best germination for 2 years (airtight jar in a cool place).",
    ),
    "haricot_nain" to SeedSavingText(
        harvestStage = "Let pods dry completely on the bush until papery and rattling.",
        extractionMethod = "Shell by hand; once completely dry, freeze for 48 hours in a sealed bag to kill bean weevils.",
        storageTip = "Airtight jar in a cool, dry place (3 years).",
    ),
    "haricot_rames" to SeedSavingText(
        harvestStage = "Dry, brittle pods at the end of the season (harvest before autumn rains).",
        extractionMethod = "Shell, dry indoors for another week, then freeze for 48 hours preventively against weevils.",
        storageTip = "Sealed glass jar in a dry place (3 years).",
    ),
    "pois" to SeedSavingText(
        harvestStage = "Dry, yellow, hard pods on the vines.",
        extractionMethod = "Shell and check that a seed cannot be dented with a fingernail before jarring.",
        storageTip = "Airtight jar in a cool, dry place (3 years).",
    ),
    "feve" to SeedSavingText(
        harvestStage = "Black, dry pods in late summer.",
        extractionMethod = "Shell, sort out damaged beans, and freeze for 48 hours after drying against weevils.",
        storageTip = "Sealed jar in a dry place (3 years).",
    ),
    "laitue" to SeedSavingText(
        harvestStage = "Let the best heads bolt (select the slowest-bolting plants!) and harvest as white pappus tufts appear.",
        extractionMethod = "Shake dry flower heads into a paper bag every 2 to 3 days, then winnow gently to separate seed from chaff.",
        storageTip = "Keeps very well in cool, dry storage (5 years).",
    ),
    "courgette" to SeedSavingText(
        harvestStage = "Do not pick young: let the fruit swell and harden until fully mature with a dry corky stem. Caution: crosses readily with other Cucurbita pepo (scallop, pumpkin); squash from unknown crosses with ornamental gourds can be bitter and toxic.",
        extractionMethod = "Scoop out, rinse seeds in a strainer (discard floaters) and dry flat for 2 weeks.",
        storageTip = "Airtight jar in a cool place (4 years).",
    ),
    "courge_butternut" to SeedSavingText(
        harvestStage = "Harvest fully ripe in autumn and cure 1 more month indoors before scooping seeds.",
        extractionMethod = "Rinse clean, discard empty floating seeds and dry on a mesh screen in the shade.",
        storageTip = "Airtight jar in a dry place (4 years). Does not cross with C. pepo or C. maxima.",
    ),
    "potimarron" to SeedSavingText(
        harvestStage = "Mature winter squash cured 4 to 6 weeks after harvest so seeds finish ripening.",
        extractionMethod = "Rinse with water only (no soap) and dry at room temperature (20–25 °C) for 2 weeks.",
        storageTip = "Airtight jar in a cool place (4 years).",
    ),
    "concombre" to SeedSavingText(
        harvestStage = "Let fruits turn yellow or brown and soften on the vine (well past eating stage).",
        extractionMethod = "Ferment pulp in a little water for 2 to 3 days like tomatoes, rinse clean and dry thoroughly.",
        storageTip = "Excellent longevity: up to 5 years in dry storage.",
    ),
    "radis" to SeedSavingText(
        harvestStage = "Harvest dry, beige seed pods in summer (watch out for wild radish nearby).",
        extractionMethod = "Crush dry pods inside a cloth and winnow away the chaff.",
        storageTip = "Long shelf life: 5 years in dry storage.",
    ),
    "roquette" to SeedSavingText(
        harvestStage = "Cut stalks when pods turn yellow and dry before they shatter.",
        extractionMethod = "Finish drying upside down in a paper bag, then thresh lightly.",
        storageTip = "5 years in an airtight jar.",
    ),
    "chou_pomme" to SeedSavingText(
        harvestStage = "Biennial: overwinter selected heads frost-free, then replant in spring to harvest dry pods in year 2.",
        extractionMethod = "Dry cut stalks on a sheet in the shade, thresh pods and screen the seed.",
        storageTip = "Long viability (5 years), so you do not need to save seed every year.",
    ),
    "carotte" to SeedSavingText(
        harvestStage = "Biennial: select the best roots in autumn, store in damp sand frost-free and replant in spring (beware wild Queen Anne's lace crossing!).",
        extractionMethod = "Harvest dry brown umbels in year 2 and rub between hands to debeard seeds.",
        storageTip = "3 years in an airtight jar in a cool place.",
    ),
    "oignon" to SeedSavingText(
        harvestStage = "Biennial: replant stored firm bulbs in spring; harvest seed heads when black seeds show inside capsules.",
        extractionMethod = "Dry heads on a sheet, then shake and winnow.",
        storageTip = "Very short viability (1 year): sow fresh seed the next season!",
    ),
    "poireau" to SeedSavingText(
        harvestStage = "Biennial: leave selected strong stems in the ground over winter; umbels flower the next spring and ripen late summer.",
        extractionMethod = "Dry umbels under cover, then shake seeds into a bucket.",
        storageTip = "Short shelf life (1 to 2 years, 1 year best): sow the next spring.",
    ),
    "panais" to SeedSavingText(
        harvestStage = "Biennial: overwinter roots in the ground and harvest brown umbels in summer of year 2.",
        extractionMethod = "Harvest dry and keep the largest flat seeds.",
        storageTip = "Very short viability (1 year): must be resown fresh each spring.",
    ),
    "betterave" to SeedSavingText(
        harvestStage = "Biennial: store roots frost-free over winter and replant in spring; crosses with Swiss chard (same species Beta vulgaris).",
        extractionMethod = "Cut stalks once seed clusters turn brown and dry.",
        storageTip = "4 years in a cool, dry place.",
    ),
    "blette" to SeedSavingText(
        harvestStage = "Hardy biennial: often overwinters in place under mulch; crosses readily with beetroot.",
        extractionMethod = "Strip dry seed clusters along the flower stalks.",
        storageTip = "4 years in an airtight jar.",
    ),
    "epinard" to SeedSavingText(
        harvestStage = "Dioecious (separate male and female plants): harvest from female plants when seeds turn yellow and hard.",
        extractionMethod = "Dry stalks in the shade, then strip seeds wearing gloves.",
        storageTip = "3 years in dry storage.",
    ),
    "basilic" to SeedSavingText(
        harvestStage = "Let a few flower spikes blossom and turn brown in late summer.",
        extractionMethod = "Rub dried calyces between your fingers over a bowl and blow away light chaff.",
        storageTip = "4 years in a dry jar.",
    ),
    "persil" to SeedSavingText(
        harvestStage = "Biennial: bolts naturally in year 2; harvest brown dry umbels.",
        extractionMethod = "Rub dry umbels inside a paper bag.",
        storageTip = "2 to 3 years in a cool place (2 years best).",
    ),
    "coriandre" to SeedSavingText(
        harvestStage = "Harvest when round fruits turn from green to straw brown.",
        extractionMethod = "Dry umbels upside down in a paper bag.",
        storageTip = "4 years in a dry jar (also doubles as spice).",
    ),
    "aneth" to SeedSavingText(
        harvestStage = "Brown umbels in late summer (keep apart from flowering fennel).",
        extractionMethod = "Shake dry umbels inside a paper bag.",
        storageTip = "3 years in a dry jar.",
    ),
    "mais_doux" to SeedSavingText(
        harvestStage = "Let ears dry on the stalks until husks are papery and kernels are hard.",
        extractionMethod = "Shell by hand discarding tip and butt kernels; keep at least 40 to 50 plants to avoid inbreeding.",
        storageTip = "2 years in a cool, dry place.",
    ),
    "chouchou" to SeedSavingText(
        harvestStage = "Let the fruit mature fully until the sprout starts emerging naturally at the blossom end.",
        extractionMethod = "Keep the whole fruit (the seed cannot be dried) in a cool, airy, frost-free spot, then plant half-buried.",
        storageTip = "Plant the following season (whole fruit, never dried seed).",
    ),
    "tournesol" to SeedSavingText(
        harvestStage = "Harvest the flower head when the back turns yellow-brown and seeds are plump and firm.",
        extractionMethod = "Net heads against birds, finish drying in the shade, then rub out the seeds.",
        storageTip = "4 years in an airtight jar in a cool, dry place.",
    ),
    "souci" to SeedSavingText(
        harvestStage = "Harvest spent blooms once curved seeds dry and brown (insect-pollinated).",
        extractionMethod = "Dry flower heads flat for a few days, then shell by hand.",
        storageTip = "4 years in a cool, dry place.",
    ),
    "tagete" to SeedSavingText(
        harvestStage = "Harvest dry beige seed pods at season end (insect-pollinated between varieties).",
        extractionMethod = "Open dry pods, separate slender black-and-white seeds and finish drying in the shade.",
        storageTip = "3 years in an airtight jar in a cool, dry place.",
    ),
)

internal fun familyDefaultSeedEn(family: BotanicalFamily): SeedSavingText = when (family) {
    BotanicalFamily.FABACEAE -> SeedSavingText(
        harvestStage = "Let pods dry completely on the plant before harvesting.",
        extractionMethod = "Shell dry, dry indoors for 1 week, then freeze for 48 hours in a sealed bag against weevils.",
        storageTip = "3 years in an airtight jar in a cool, dry place.",
    )
    BotanicalFamily.SOLANACEAE -> SeedSavingText(
        harvestStage = "Harvest fully ripe fruits from healthy plants.",
        extractionMethod = "Extract, wash (or ferment if gelatinous pulp) and dry in the shade.",
        storageTip = "3 years in an airtight jar in a cool place.",
    )
    BotanicalFamily.BRASSICACEAE -> SeedSavingText(
        harvestStage = "Harvest dry, beige seed pods before they split open.",
        extractionMethod = "Dry on a sheet in the shade, thresh pods and winnow.",
        storageTip = "Long shelf life (5 years) in cool, dry storage.",
    )
    BotanicalFamily.CUCURBITACEAE -> SeedSavingText(
        harvestStage = "Let fruits mature well beyond the eating stage.",
        extractionMethod = "Rinse seeds clean (discard floaters) and dry for 2 weeks.",
        storageTip = "4 years in cool, dry storage.",
    )
    BotanicalFamily.ASTERACEAE, BotanicalFamily.VALERIANACEAE -> SeedSavingText(
        harvestStage = "Harvest dry seed heads before wind dispersal.",
        extractionMethod = "Shake into a paper bag and winnow gently.",
        storageTip = "4 years in an airtight jar in a cool place.",
    )
    BotanicalFamily.APIACEAE -> SeedSavingText(
        harvestStage = "Harvest dry, brown umbels at full maturity.",
        extractionMethod = "Dry in bundles, then rub to release seeds.",
        storageTip = "2 years in a cool, dry place.",
    )
    else -> SeedSavingText(
        harvestStage = "Harvest dry fruits or capsules from healthy, vigorous plants.",
        extractionMethod = "Clean dry (or rinse if fleshy) and dry completely in the shade before jarring.",
        storageTip = "3 years in an airtight jar in a cool, dry place.",
    )
}

internal fun SeedSavingProfile.englishText(): SeedSavingText? {
    SEED_PROFILE_EN[vegetableId]?.let { return it }
    if (pollination == PollinationType.VEGETATIVE) return VEGETATIVE_PROFILE_EN
    val veg = VegetableCatalog.getById(vegetableId) ?: return null
    return familyDefaultSeedEn(veg.family)
}

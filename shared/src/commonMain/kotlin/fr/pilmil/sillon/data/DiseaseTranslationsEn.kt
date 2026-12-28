package fr.pilmil.sillon.data

internal data class DiseaseText(
    val name: String,
    val symptoms: List<String>,
    val causes: List<String>,
    val organicRemedies: List<String>,
    val preventiveMeasures: List<String>,
)

internal val DISEASE_EN: Map<String, DiseaseText> = mapOf(
    "mildiou" to DiseaseText(
        name = "Late / downy blight (mildew)",
        symptoms = listOf(
            "Oily brown blotches on the upper surface of leaves",
            "Gray-white fuzzy growth on leaf undersides in humid weather",
            "Rapid scorching and dieback of foliage",
            "Firm, marbled brown patches on green tomatoes",
            "Dark brown cankers on stems",
        ),
        causes = listOf(
            "Relative humidity above 90% paired with wet foliage",
            "Mild temperatures between 15 and 25°C",
            "Overhead watering or rain splash",
            "Poor airflow through dense foliage",
        ),
        organicRemedies = listOf(
            "Measured Bordeaux mixture preventively before rain (max 4 g copper/m²/year)",
            "Horsetail decoction diluted to 10% to strengthen leaf surfaces",
            "Remove and destroy affected leaves and fruit immediately",
            "Water strictly at the base without wetting the foliage",
            "Willow or nettle tea to support plant vigor",
        ),
        preventiveMeasures = listOf(
            "Grow tomatoes under a rain shelter or ventilated greenhouse",
            "Space plants generously (at least 60 cm apart)",
            "Mulch soil to prevent rain splash onto lower leaves",
            "Avoid planting potatoes right next to tomatoes",
        ),
    ),
    "oidium" to DiseaseText(
        name = "Powdery mildew",
        symptoms = listOf(
            "White powdery or floury coating on the upper side of leaves",
            "Yellowing, browning and drying of foliage",
            "Noticeably slowed plant and fruit growth",
        ),
        causes = listOf(
            "Large temperature swings between warm days and damp nights",
            "Warm, dry days followed by heavy night dew",
            "Poor air circulation between rows",
        ),
        organicRemedies = listOf(
            "Potassium or sodium bicarbonate spray (5 g/L water with 1 teaspoon liquid soap)",
            "Skim milk diluted to 10% sprayed in bright sunlight",
            "Wettable sulfur dusting as a preventive measure",
            "Remove the first affected lower leaves",
        ),
        preventiveMeasures = listOf(
            "Water at the base in the morning rather than the evening",
            "Give plants generous spacing for good airflow",
            "Avoid excess nitrogen fertilizer, which creates soft, vulnerable tissue",
        ),
    ),
    "cul_noir" to DiseaseText(
        name = "Blossom end rot",
        symptoms = listOf(
            "Circular dark green then sunken black patch at the blossom end of the fruit",
            "Lower part of the fruit turns firm, leathery and necrotic",
            "Abnormal premature ripening of affected fruit",
        ),
        causes = listOf(
            "Poor calcium uptake caused by irregular watering",
            "Spells of high heat alternating with root drought",
            "Excess ammonium nitrogen competing with calcium",
        ),
        organicRemedies = listOf(
            "Keep watering strictly steady and consistent",
            "Apply an 8–10 cm thick mulch layer to stabilize soil moisture",
            "Water at the base with diluted milk or add a calcium-rich amendment (maerl/lithothamnium)",
            "Remove damaged fruits to relieve the plant",
        ),
        preventiveMeasures = listOf(
            "Use steady drip watering",
            "Light autumn liming if soil is strongly acidic",
            "Mulch generously right after transplanting",
        ),
    ),
    "pucerons" to DiseaseText(
        name = "Aphids",
        symptoms = listOf(
            "Clusters of tiny green, black or gray insects under leaves and on tender shoots",
            "Curled, blistered and distorted leaves",
            "Sticky, glossy residue (honeydew) on foliage",
            "Black sooty mold coating leaves",
            "Trails of ants farming and defending colonies",
        ),
        causes = listOf(
            "Excess nitrogen fertilizer pushing overly soft, sugary shoots",
            "Shortage of natural predators (ladybirds, hoverflies, lacewings)",
            "Warm, still spring weather",
        ),
        organicRemedies = listOf(
            "Liquid soft-soap spray (20 g/L lukewarm water) on leaf undersides",
            "Diluted nettle tea (10%) or rhubarb leaf spray",
            "Release native ladybird larvae (Adalia bipunctata)",
            "Strong jet of water to knock colonies off mechanically",
        ),
        preventiveMeasures = listOf(
            "Plant nasturtiums along edges as an aphid trap crop",
            "Keep flower strips to shelter hoverflies and ladybirds",
            "Avoid broad-spectrum insecticides",
        ),
    ),
    "altises" to DiseaseText(
        name = "Flea beetles",
        symptoms = listOf(
            "Leaves peppered with countless small, neat round holes (sieve effect)",
            "Tiny 2 mm black or metallic beetles that leap away when approached",
            "Sudden growth check on young radishes, arugula and brassicas",
        ),
        causes = listOf(
            "Hot, dry, sunny weather",
            "Dry, dusty soil surface",
        ),
        organicRemedies = listOf(
            "Water the soil surface and mist foliage lightly (flea beetles dislike dampness)",
            "Cover seedbeds immediately with fine insect mesh (0.8 mm)",
            "Maintain damp mulch to keep the soil surface cool and moist",
            "Dust young leaves lightly with sifted wood ash or diatomaceous earth",
        ),
        preventiveMeasures = listOf(
            "Keep beds mulched and evenly moist during heat spells",
            "Avoid leaving brassica seedlings exposed in dry weather",
        ),
    ),
    "rouille" to DiseaseText(
        name = "Rust",
        symptoms = listOf(
            "Raised bright orange, reddish-brown or rust-colored pustules beneath leaves",
            "Matching yellow spots on the upper leaf surface",
            "Gradual dieback of leaf tips on garlic, onion or leek",
        ),
        causes = listOf(
            "Humid air paired with mild temperatures (15–22°C)",
            "Overly dense planting that traps moisture",
        ),
        organicRemedies = listOf(
            "Horsetail decoction spray to strengthen foliage",
            "Remove affected leaves as soon as the first pustules appear",
            "Garlic extract spray with a mild natural soap spreader",
            "Light dose of Bordeaux mixture where appropriate",
        ),
        preventiveMeasures = listOf(
            "Grow on raised ridges so excess water drains away quickly",
            "Rotate alliums for at least 3 years",
        ),
    ),
    "limaces" to DiseaseText(
        name = "Slugs and snails",
        symptoms = listOf(
            "Young seedlings sliced cleanly at the stem overnight",
            "Large ragged, irregular holes in lettuce and squash leaves",
            "Shiny silvery trails of dried mucus on plants and soil",
        ),
        causes = listOf(
            "Persistent rainy weather and cool, damp nights",
            "Plentiful damp hiding places (tall grass, boards, wood piles)",
        ),
        organicRemedies = listOf(
            "Ferric phosphate pellets (safe for hedgehogs and pets)",
            "Physical barriers: crushed eggshells, dry sawdust or coffee grounds",
            "Beer traps or flat tiles laid on the soil and checked each morning for hand-picking",
            "Encourage natural predators (hedgehogs, toads, ground beetles, slow worms)",
        ),
        preventiveMeasures = listOf(
            "Water in the morning instead of evening so the soil surface dries before night",
            "Shield young transplants with cloches or cut bottles",
        ),
    ),
    "mouche_carotte" to DiseaseText(
        name = "Carrot rust fly",
        symptoms = listOf(
            "Feathery tops turning reddish, bronze or purple, then yellow",
            "Winding brown, necrotic tunnels carved inside the root",
            "Rotting roots unsuitable for storage",
        ),
        causes = listOf(
            "Spring and summer fly flights drawn to the scent of crushed carrot foliage",
            "Thinning rows during daytime, releasing attractive scents",
        ),
        organicRemedies = listOf(
            "Cover rows immediately with fine insect mesh (0.8 mm) from sowing to harvest",
            "Alternate carrot rows with leek or onion rows",
            "Spray tansy, fern or garlic infusion to mask leaf scent",
            "Always thin rows in the evening or during calm, rainy weather",
        ),
        preventiveMeasures = listOf(
            "Shift sowing dates (early under frames in February, or late in June to dodge the first flight)",
            "Interplant closely with alliums",
        ),
    ),
    "teigne_poireau" to DiseaseText(
        name = "Leek moth",
        symptoms = listOf(
            "Leaves pierced with thin, pale, translucent window-pane mines",
            "Shredded foliage split into strips",
            "Small 10 mm pale-green brown-headed caterpillars inside the shaft",
            "Foul-smelling secondary bacterial rot inside the leek heart",
        ),
        causes = listOf(
            "Nocturnal moth flights from April to October",
            "Dry, warm spells encouraging multiple generations",
        ),
        organicRemedies = listOf(
            "Fine insect mesh (0.8 mm) draped over hoops right after planting",
            "Pair with carrots or celery to confuse egg-laying moths",
            "Bacillus thuringiensis (Bt) kurstaki spray as soon as first mines appear",
            "Cut foliage cleanly above the white shaft: plants regrow cleanly while removing larvae",
        ),
        preventiveMeasures = listOf(
            "Briefly inspect and rinse young leek roots and leaf tips before transplanting",
            "Keep insect mesh in place until autumn frosts arrive",
        ),
    ),
    "pieride_chou" to DiseaseText(
        name = "Cabbage white caterpillar",
        symptoms = listOf(
            "Cabbage leaves skeletonized down to the main veins",
            "Clusters of hungry yellow-green caterpillars marked with black dots",
            "Abundant dark droppings inside the head",
            "Frequent white butterflies spotted with black hovering over the bed",
        ),
        causes = listOf(
            "Egg clusters laid beneath leaves by white butterflies",
            "Warm temperate weather from May to October",
        ),
        organicRemedies = listOf(
            "Spray Bacillus thuringiensis (Bt) onto foliage as caterpillars hatch",
            "Keep 1 mm insect mesh supported above brassica plants",
            "Regularly hand-check leaf undersides to wipe away egg clusters",
            "Plant strong-scented herbs nearby (mint, thyme, sage, lemon balm)",
        ),
        preventiveMeasures = listOf(
            "Place insect mesh immediately after transplanting",
            "Keep diverse flower margins for parasitic wasps and birds",
        ),
    ),
    "botrytis" to DiseaseText(
        name = "Gray mold (Botrytis)",
        symptoms = listOf(
            "Thick, fluffy mouse-gray fungal fuzz coating affected tissue",
            "Soft, watery rot on fruit, stems and crowns",
            "Rapid wilting of flowers and fruit clusters",
        ),
        causes = listOf(
            "Saturated humidity (above 95%) and stagnant air inside greenhouses or tunnels",
            "Fresh pruning wounds or mechanical damage",
            "Decaying plant debris left on the soil",
        ),
        organicRemedies = listOf(
            "Provide maximum daily ventilation in greenhouses and shelters",
            "Prune out infected parts cleanly with alcohol-sanitized shears",
            "Spray horsetail decoction to help dry surfaces and toughen tissue",
            "Dust pruning cuts with kaolin clay or maerl powder",
        ),
        preventiveMeasures = listOf(
            "Avoid pruning in rainy or very damp weather",
            "Clear away fallen plant debris promptly",
        ),
    ),
    "fonte_des_semis" to DiseaseText(
        name = "Damping-off",
        symptoms = listOf(
            "Young seedlings pinch and blacken at soil level, then collapse",
            "Sudden bare patches appearing before seedlings even emerge",
            "Soft rot and collapse of embryonic roots",
        ),
        causes = listOf(
            "Cold, waterlogged seed-starting mix",
            "Overly dense sowing with poor airflow",
            "Reused, unsterile potting soil",
        ),
        organicRemedies = listOf(
            "Sow thinly so air circulates between seedlings",
            "Water gently from below using room-temperature water",
            "Dust the surface lightly with finely crushed charcoal",
            "Mist lightly with chamomile tea or mild garlic decoction",
        ),
        preventiveMeasures = listOf(
            "Use fresh, light, well-draining seed-starting mix",
            "Wash trays and pots in hot soapy water before reuse",
            "Keep seedlings warm, bright and well ventilated",
        ),
    ),
    "doryphore" to DiseaseText(
        name = "Colorado potato beetle",
        symptoms = listOf(
            "Rapid, complete defoliation of potato or eggplant foliage",
            "Distinctive yellow-and-black striped beetles (10 stripes)",
            "Plump reddish-orange larvae with two rows of black dots along their sides",
            "Bright orange egg clusters underneath leaves",
        ),
        causes = listOf(
            "Adult beetles overwintering buried in the soil",
            "Growing nightshades repeatedly on the same plot",
        ),
        organicRemedies = listOf(
            "Daily hand-picking of adults and larvae, crushing egg clusters",
            "Targeted biological treatment with Bacillus thuringiensis var. tenebrionis",
            "Interplant blue flax as a companion experiment between rows",
            "Thick straw mulch to slow emerging spring adults",
        ),
        preventiveMeasures = listOf(
            "Rotate nightshades for at least 4 years",
            "Earth up regularly and maintain generous mulch",
        ),
    ),
    "anthracnose" to DiseaseText(
        name = "Anthracnose",
        symptoms = listOf(
            "Sunken round brown or black spots edged with red on pods",
            "Dead streaks along veins on leaf undersides",
            "Brown-stained seeds inside pods",
        ),
        causes = listOf(
            "Mild (15–22°C), very rainy weather",
            "Infected seed lots",
        ),
        organicRemedies = listOf(
            "Remove and destroy diseased plants",
            "Spray horsetail decoction or Bordeaux mixture before flowering",
            "Never work or harvest among rows while foliage is wet",
        ),
        preventiveMeasures = listOf(
            "Use certified healthy, disease-free seed only",
            "Follow a 3-year crop rotation",
        ),
    ),
    "alternariose" to DiseaseText(
        name = "Early blight (Alternaria)",
        symptoms = listOf(
            "Rounded brown spots with concentric target rings, often ringed with a yellow halo",
            "Starts on lower, older leaves and climbs steadily up the plant",
            "Yellowing and drop of lower foliage",
            "Dark sunken lesions near the stem end of tomato fruit",
            "Elongated dark brown lesions on stems",
        ),
        causes = listOf(
            "Alternating damp nights (dew) and warm days around 24–29°C",
            "Spores surviving in crop debris and soil, splashed up by rain or watering",
            "Stressed plants: low nitrogen, drought stress or late-season fatigue",
        ),
        organicRemedies = listOf(
            "Remove and dispose of affected leaves as soon as spots appear",
            "Preventive Bordeaux mixture on susceptible crops (max 4 g copper/m²/year)",
            "Horsetail decoction to support foliage resilience",
            "Water at the base in the morning without wetting leaves",
            "Top-dress with mature compost to avoid nitrogen stress",
        ),
        preventiveMeasures = listOf(
            "Rotate 3–4 years without tomatoes, potatoes or eggplants on the same spot",
            "Mulch the ground to block rain splash",
            "Prune leaves touching the soil on the bottom 30 cm",
            "Remove end-of-season debris; do not home-compost infected plants",
        ),
    ),
    "moucherons_terreau" to DiseaseText(
        name = "Fungus gnats",
        symptoms = listOf(
            "Tiny black gnats (2–3 mm) rising from potting mix when watered",
            "Translucent larvae with black heads in the top few centimeters of damp mix",
            "Slow growth and wilting of young potted seedlings",
            "Fine roots nibbled, opening the way to root fungi",
        ),
        causes = listOf(
            "Potting mix kept constantly soggy on top (frequent indoor watering)",
            "Rich, damp peat or poorly decomposed organic mix",
        ),
        organicRemedies = listOf(
            "Let the top 2–3 cm of mix dry out between waterings",
            "Water from below via the saucer, draining excess after 20 minutes",
            "Place yellow sticky traps near pots to catch adults",
            "Drench soil with beneficial nematodes (Steinernema feltiae) for larvae",
        ),
        preventiveMeasures = listOf(
            "Top-dress pots with 1 cm of coarse sand or fine grit to deter egg-laying",
            "Never leave water standing in saucers",
        ),
    ),
    "tetranyques" to DiseaseText(
        name = "Spider mites",
        symptoms = listOf(
            "Tiny yellow or pale stippling dots across upper leaf surfaces",
            "Fine silky webbing visible at leaf axils and undersides",
            "Minute mites (under 0.5 mm, yellow or reddish) beneath leaves",
            "Drying and premature leaf drop",
        ),
        causes = listOf(
            "Warm, very dry air (heated apartments, above radiators, scorching balconies)",
            "Low ambient humidity (under 40%)",
        ),
        organicRemedies = listOf(
            "Mist foliage regularly (top and bottom) with soft water to raise humidity",
            "Shower the plant with lukewarm water to wash away webbing and mites",
            "Spray diluted liquid soft soap (15 mL/L) underneath leaves for heavier outbreaks",
            "Release predatory mites (Phytoseiulus persimilis or Amblyseius californicus)",
        ),
        preventiveMeasures = listOf(
            "Keep pots away from radiators and dry drafts",
            "Set pots on a tray of damp clay pebbles (base clear of standing water)",
        ),
    ),
    "cochenilles" to DiseaseText(
        name = "Scale insects and mealybugs",
        symptoms = listOf(
            "White cottony tufts (mealybugs) or tiny motionless brown shields along stems and veins",
            "Sticky glossy residue (honeydew) on leaves, sometimes topped with black sooty mold",
            "Yellowing foliage and steady decline of potted plants",
        ),
        causes = listOf(
            "Introduced on a newly brought-in indoor or sheltered-balcony plant",
            "Still air, steady warmth and excess nitrogen fertilizer",
        ),
        organicRemedies = listOf(
            "Remove pests manually with a cotton swab dipped in soapy water or diluted alcohol",
            "Spray water mixed with liquid soft soap (1 tbsp/L) and vegetable oil (1 tsp/L)",
            "Isolate the affected pot immediately from other houseplants",
        ),
        preventiveMeasures = listOf(
            "Inspect leaf undersides and stems of every new plant before grouping it",
            "Ventilate indoor growing areas regularly",
        ),
    ),
    "etiolement" to DiseaseText(
        name = "Etiolation (low light)",
        symptoms = listOf(
            "Unusually long, thin, pale stems stretching and flopping over",
            "Wide gaps between leaf nodes",
            "Small pale-green or yellowish leaves leaning toward the window",
            "Young seedlings collapsing under their own weight",
        ),
        causes = listOf(
            "Insufficient indoor light (too far from window, north exposure, short winter days)",
            "Room too warm (20–22°C) relative to available light",
        ),
        organicRemedies = listOf(
            "Move the pot as close as possible to a bright South, South-East or South-West window",
            "Add a full-spectrum LED grow light (12–14 h/day) 15–25 cm above the canopy",
            "Lower room temperature slightly at night to slow stretching",
            "For leggy tomato seedlings: repot deeply, burying the stem up to the first leaves",
        ),
        preventiveMeasures = listOf(
            "Rotate windowsill pots a quarter-turn every 2–3 days",
            "Avoid sowing too early without supplemental light in rooms above 19°C",
        ),
    ),
    "exces_eau_racines" to DiseaseText(
        name = "Overwatering and root rot",
        symptoms = listOf(
            "Lower leaves turning yellow, soft and dropping even though mix is wet",
            "Paradoxical wilting while the pot feels heavy and waterlogged",
            "Brown, mushy, foul-smelling roots when unpotted (instead of firm white roots)",
            "White or greenish mold crust on the soil surface",
        ),
        causes = listOf(
            "Watering too often without waiting for mix to partially dry",
            "Pot with no drainage hole or water left sitting in the saucer",
            "Compacted, airless potting mix",
        ),
        organicRemedies = listOf(
            "Stop watering and empty the saucer immediately",
            "Unpot, shake off soggy mix and trim brown rotten roots with clean shears",
            "Repot into fresh, airy mix blended with perlite, pumice or bottom drainage grit",
        ),
        preventiveMeasures = listOf(
            "Always use pots with drainage holes and a free-draining base",
            "Check soil 2–3 cm deep with a finger: water only when it feels dry",
            "Empty saucers 15–20 minutes after every watering",
        ),
    ),
    "manque_eau" to DiseaseText(
        name = "Water stress (underwatering / heat)",
        symptoms = listOf(
            "Limp, dull, drooping leaves during the day while potting mix feels dry and light",
            "Leaf edges browning, drying out and turning crisp",
            "Root ball shrunk back and pulled away from pot walls",
            "Premature drop of blossoms or young fruit on exposed balconies",
        ),
        causes = listOf(
            "Too little water or gaps too long for the pot volume",
            "Pot too small or exposed to blazing sun and wind",
            "Hydrophobic root ball: water runs down pot sides without soaking the core",
        ),
        organicRemedies = listOf(
            "Soak the pot in a basin of room-temperature water for 15–20 minutes until bubbles stop, then drain well",
            "Move the pot temporarily to partial shade while foliage recovers",
            "Water early in the morning or evening, never on scorching midday soil",
        ),
        preventiveMeasures = listOf(
            "Mulch pot surfaces (hemp, flax or fine wood chips) to cut evaporation",
            "Choose deeper pots and avoid small black pots in full sun",
            "Lightly loosen crusted soil before watering",
        ),
    ),
    "hernie_chou" to DiseaseText(
        name = "Clubroot",
        symptoms = listOf(
            "Irregular galls and swollen, distorted roots and stem base (club-like shape)",
            "Sudden wilting of foliage during warm daytime hours, recovering overnight at first",
            "Outer leaves turning yellow or purplish with stunted growth",
        ),
        causes = listOf(
            "Acidic (pH < 6.5), wet and poorly drained soil favoring resting spore germination",
            "Repeated brassica crops (cabbage, radish, turnip, arugula) in the same bed",
            "Spread via soil clinging to tools, boots or transplants",
        ),
        organicRemedies = listOf(
            "Pull up and discard affected plants with galls (never compost them)",
            "Apply agricultural lime or maerl carefully to raise soil pH toward 6.8–7.2",
            "Improve drainage and grow on raised beds",
        ),
        preventiveMeasures = listOf(
            "Keep a long break of at least 7 years without brassicas",
            "Clean tools and avoid moving soil from an affected bed",
            "Remove brassica weeds (shepherd's purse, wild mustard) that maintain inoculum",
        ),
    ),
)

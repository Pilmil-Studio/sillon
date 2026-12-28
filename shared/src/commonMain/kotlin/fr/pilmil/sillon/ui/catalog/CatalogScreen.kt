package fr.pilmil.sillon.ui.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.data.SeedSavingCatalog
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.data.localizedAdvice
import fr.pilmil.sillon.data.localizedExtractionMethod
import fr.pilmil.sillon.data.localizedHarvestStage
import fr.pilmil.sillon.data.localizedLabel
import fr.pilmil.sillon.data.localizedName
import fr.pilmil.sillon.data.localizedStorageTip
import fr.pilmil.sillon.model.BotanicalFamily
import fr.pilmil.sillon.model.PollinationType
import fr.pilmil.sillon.model.SeedDifficulty
import fr.pilmil.sillon.model.Vegetable
import fr.pilmil.sillon.model.incomingBad
import fr.pilmil.sillon.model.incomingGood
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.note
import fr.pilmil.sillon.ui.components.SillonBadge
import fr.pilmil.sillon.ui.components.SillonCard
import fr.pilmil.sillon.ui.components.VegetableIcon
import fr.pilmil.sillon.ui.seeds.localizedLabel
import fr.pilmil.sillon.ui.theme.SillonTheme
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    vegetables: List<Vegetable>,
    onSelectVegetable: (Vegetable) -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFamily by remember { mutableStateOf<BotanicalFamily?>(null) }
    var onlyIndoorSuitable by remember { mutableStateOf(false) }
    var onlyEasySeeds by remember { mutableStateOf(false) }
    var expandedVegetableId by remember { mutableStateOf<String?>(null) }

    val filteredVegetables = remember(vegetables, searchQuery, selectedFamily, onlyIndoorSuitable, onlyEasySeeds) {
        vegetables.filter { plant ->
            val matchesQuery = searchQuery.isBlank() ||
                    plant.name.contains(searchQuery, ignoreCase = true) ||
                    plant.localizedName().contains(searchQuery, ignoreCase = true) ||
                    plant.latinName.contains(searchQuery, ignoreCase = true)
            val matchesFamily = selectedFamily == null || plant.family == selectedFamily
            val matchesIndoor = !onlyIndoorSuitable || plant.indoorSuitable
            val matchesEasySeeds = !onlyEasySeeds || SeedSavingCatalog.forVegetable(plant).let { profile ->
                profile.pollination != PollinationType.VEGETATIVE && profile.difficulty == SeedDifficulty.FACILE
            }
            matchesQuery && matchesFamily && matchesIndoor && matchesEasySeeds
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // En-tête
        item {
            Column {
                Text(
                    text = stringResource(Res.string.catalog_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = pluralStringResource(Res.plurals.catalog_subtitle, vegetables.size, vegetables.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Barre de recherche
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                placeholder = {
                    Text(
                        text = stringResource(Res.string.catalog_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(Res.string.catalog_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
                singleLine = true,
            )
        }

        // Filtres par famille botanique
        item {
            val families = listOf(
                null to stringResource(Res.string.catalog_filter_all),
                BotanicalFamily.SOLANACEAE to stringResource(Res.string.family_solanaceae),
                BotanicalFamily.FABACEAE to stringResource(Res.string.family_fabaceae),
                BotanicalFamily.BRASSICACEAE to stringResource(Res.string.family_brassicaceae),
                BotanicalFamily.APIACEAE to stringResource(Res.string.family_apiaceae),
                BotanicalFamily.CUCURBITACEAE to stringResource(Res.string.family_cucurbitaceae),
                BotanicalFamily.ALLIACEAE to stringResource(Res.string.family_alliaceae),
                BotanicalFamily.ASTERACEAE to stringResource(Res.string.family_asteraceae),
                BotanicalFamily.LAMIACEAE to stringResource(Res.string.family_lamiaceae),
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(horizontal = 2.dp),
            ) {
                item {
                    Surface(
                        modifier = Modifier.clickable { onlyIndoorSuitable = !onlyIndoorSuitable },
                        shape = RoundedCornerShape(10.dp),
                        color = if (onlyIndoorSuitable) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (onlyIndoorSuitable) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Text(
                            text = stringResource(Res.string.catalog_filter_indoor),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (onlyIndoorSuitable) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (onlyIndoorSuitable) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .selectable(
                                selected = onlyEasySeeds,
                                role = Role.Checkbox,
                                onClick = { onlyEasySeeds = !onlyEasySeeds },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (onlyEasySeeds) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (onlyEasySeeds) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                            ),
                        ) {
                            Text(
                                text = stringResource(Res.string.catalog_filter_easy_seeds),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (onlyEasySeeds) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (onlyEasySeeds) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
                items(families) { (family, label) ->
                    val isSelected = selectedFamily == family
                    Surface(
                        modifier = Modifier.clickable { selectedFamily = family },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Text(
                            text = label,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        }

        // Liste des cartes de légumes
        items(filteredVegetables, key = { it.id }) { vegetable ->
            val isExpanded = expandedVegetableId == vegetable.id
            VegetableCard(
                vegetable = vegetable,
                isExpanded = isExpanded,
                onToggleExpand = {
                    expandedVegetableId = if (isExpanded) null else vegetable.id
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VegetableCard(
    vegetable: Vegetable,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    SillonCard(
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outline,
        onClick = onToggleExpand,
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    VegetableIcon(
                        vegetable = vegetable,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vegetable.localizedName(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = vegetable.latinName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontStyle = FontStyle.Italic,
                    )
                }
                SillonBadge(
                    text = stringResource(Res.string.catalog_density, vegetable.squareFootDensity),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ligne résumée : Famille + Température + Besoins
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SillonBadge(
                    text = vegetable.family.localizedLabel(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    textColor = MaterialTheme.colorScheme.onSurface,
                )
                SillonBadge(
                    text = stringResource(Res.string.catalog_germination, vegetable.tempGerminationMin),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    icon = Icons.Filled.Thermostat,
                )
                SillonBadge(
                    text = vegetable.waterNeed.localizedLabel(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    textColor = SillonTheme.colors.synergy,
                    icon = Icons.Filled.WaterDrop,
                )
                if (vegetable.indoorSuitable) {
                    SillonBadge(
                        text = stringResource(Res.string.catalog_indoor_pot),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // Détails dépliés
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    // Conseil agronomique
                    Text(
                        text = stringResource(Res.string.catalog_advice_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = vegetable.localizedAdvice(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp,
                    )

                    if (vegetable.heirloomVarieties.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(Res.string.catalog_heirloom_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = vegetable.heirloomVarieties.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    val seedProfile = remember(vegetable.id) { SeedSavingCatalog.forVegetable(vegetable) }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(Res.string.catalog_seed_saving_title).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.08.em,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (seedProfile.pollination == PollinationType.VEGETATIVE) {
                            stringResource(
                                Res.string.catalog_seed_saving_vegetative_summary,
                                seedProfile.pollination.localizedLabel(),
                                seedProfile.difficulty.localizedLabel(),
                            )
                        } else {
                            pluralStringResource(
                                Res.plurals.catalog_seed_saving_summary,
                                seedProfile.viabilityYears,
                                seedProfile.pollination.localizedLabel(),
                                seedProfile.difficulty.localizedLabel(),
                                seedProfile.viabilityYears,
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (seedProfile.isolationMeters > 0) {
                        Text(
                            text = stringResource(Res.string.catalog_seed_saving_isolation, seedProfile.isolationMeters, seedProfile.minSeedPlants),
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (seedProfile.isBiennial) {
                        Text(
                            text = stringResource(Res.string.catalog_seed_saving_biennial),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${seedProfile.localizedHarvestStage()} ${seedProfile.localizedExtractionMethod()} ${seedProfile.localizedStorageTip()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 19.sp,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Relations lues dans les deux sens : celles de cette fiche, puis celles que d'autres fiches déclarent vers elle.
                    val goodFromOthers = remember(vegetable.id) { vegetable.incomingGood(VegetableCatalog.ALL_VEGETABLES) }
                    val badFromOthers = remember(vegetable.id) { vegetable.incomingBad(VegetableCatalog.ALL_VEGETABLES) }

                    if (vegetable.goodCompanions.isNotEmpty() || goodFromOthers.isNotEmpty() ||
                        vegetable.badCompanions.isNotEmpty() || badFromOthers.isNotEmpty()
                    ) {
                        Text(
                            text = stringResource(Res.string.evidence_explanation),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Compagnons favorables
                    if (vegetable.goodCompanions.isNotEmpty() || goodFromOthers.isNotEmpty()) {
                        Text(
                            text = stringResource(Res.string.catalog_good_neighbors),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            vegetable.goodCompanions.forEach { companion ->
                                SillonBadge(
                                    text = companion.note(companionName(companion.targetPlantId), ownerVegetableId = vegetable.id),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            goodFromOthers.forEach { (other, companion) ->
                                SillonBadge(
                                    text = companion.note(other.localizedName(), ownerVegetableId = other.id, fromTheirSheet = true),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Compagnons antagonistes
                    if (vegetable.badCompanions.isNotEmpty() || badFromOthers.isNotEmpty()) {
                        Text(
                            text = stringResource(Res.string.catalog_keep_away),
                            style = MaterialTheme.typography.labelSmall,
                            color = SillonTheme.colors.alert,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            vegetable.badCompanions.forEach { bad ->
                                SillonBadge(
                                    text = bad.note(companionName(bad.targetPlantId), ownerVegetableId = vegetable.id),
                                    containerColor = SillonTheme.colors.alertContainer,
                                    textColor = SillonTheme.colors.onAlertContainer,
                                    icon = Icons.Filled.Warning,
                                )
                            }
                            badFromOthers.forEach { (other, bad) ->
                                SillonBadge(
                                    text = bad.note(other.localizedName(), ownerVegetableId = other.id, fromTheirSheet = true),
                                    containerColor = SillonTheme.colors.alertContainer,
                                    textColor = SillonTheme.colors.onAlertContainer,
                                    icon = Icons.Filled.Warning,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Nom affiché d'une plante cible, ou son identifiant lisible si elle n'est pas au catalogue. */
private fun companionName(id: String): String =
    VegetableCatalog.getById(id)?.localizedName() ?: id.replace('_', ' ').replaceFirstChar { it.uppercase() }

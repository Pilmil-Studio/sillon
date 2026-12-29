package fr.pilmil.sillon.ui.doctor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import fr.pilmil.sillon.data.VegetableCatalog
import fr.pilmil.sillon.data.currentLanguageCode
import fr.pilmil.sillon.data.localizedName6
import fr.pilmil.sillon.engine.SeedlingFilter
import fr.pilmil.sillon.engine.SeedlingGuideEngine
import fr.pilmil.sillon.model.CotyledonShape
import fr.pilmil.sillon.model.SeedlingKind
import fr.pilmil.sillon.model.SeedlingProfile
import fr.pilmil.sillon.model.StemOrScentTrait
import fr.pilmil.sillon.model.TrueLeafTrait
import fr.pilmil.sillon.shared.resources.*
import fr.pilmil.sillon.ui.theme.SillonTheme
import org.jetbrains.compose.resources.stringResource

/**
 * Feuille modale autonome pour ouvrir « Semis ou adventice ? » depuis l'accueil.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeedlingGuideModalSheet(
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text(stringResource(Res.string.seedling_close))
                }
            }
            SeedlingGuidePanel(maxDisplayed = 12)
        }
    }
}

/**
 * Jalon 1 Extension B — Clé visuelle hors-ligne « Semis ou adventice ? ».
 * Respecte strictement les règles UI Pilmil : surface plate continue, angles ≤ 4 dp,
 * labels mono MAJUSCULES 11.sp, zéro emoji, cibles ≥ 48 dp.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeedlingGuidePanel(
    modifier: Modifier = Modifier,
    initialCotyledon: CotyledonShape? = null,
    initialKind: SeedlingKind? = null,
    maxDisplayed: Int = 30,
) {
    val languageCode = currentLanguageCode()
    val engine = remember { SeedlingGuideEngine() }
    val haptics = LocalHapticFeedback.current

    var selectedKind by rememberSaveable { mutableStateOf<SeedlingKind?>(initialKind) }
    var selectedCotyledon by rememberSaveable { mutableStateOf<CotyledonShape?>(initialCotyledon) }
    var selectedTrueLeaf by rememberSaveable { mutableStateOf<TrueLeafTrait?>(null) }
    var selectedStem by rememberSaveable { mutableStateOf<StemOrScentTrait?>(null) }
    var query by rememberSaveable { mutableStateOf("") }

    val filter = SeedlingFilter(
        kind = selectedKind,
        cotyledon = selectedCotyledon,
        trueLeaf = selectedTrueLeaf,
        stemTrait = selectedStem,
        query = query,
    )
    val matches = remember(filter, languageCode) { engine.filter(filter, languageCode) }
    val uncertain = remember(filter, matches, languageCode) { engine.isUncertain(filter, matches, languageCode) }
    val hasAnyFilter = selectedKind != null || selectedCotyledon != null || selectedTrueLeaf != null || selectedStem != null || query.isNotBlank()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(Res.string.seedling_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                if (hasAnyFilter) {
                    TextButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedKind = null
                            selectedCotyledon = null
                            selectedTrueLeaf = null
                            selectedStem = null
                            query = ""
                        },
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(stringResource(Res.string.seedling_reset))
                    }
                }
            }

            // Filtre Tout / Culture / Adventice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    null to stringResource(Res.string.seedling_kind_all),
                    SeedlingKind.CROP to stringResource(Res.string.seedling_kind_crop),
                    SeedlingKind.WEED to stringResource(Res.string.seedling_kind_weed),
                ).forEach { (kind, label) ->
                    FilterTabChip(
                        label = label,
                        selected = selectedKind == kind,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedKind = kind
                        },
                    )
                }
            }

            // Recherche texte libre
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(Res.string.seedling_search_label)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(Res.string.catalog_clear))
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
            )

            // Sélecteur visuel de cotylédons avec schémas Canvas
            MonoSectionHeader(stringResource(Res.string.seedling_cotyledon_label))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CotyledonShape.entries.forEach { shape ->
                    val selected = selectedCotyledon == shape
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .selectable(
                                selected = selected,
                                role = Role.Checkbox,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCotyledon = if (selected) null else shape
                                },
                            ),
                        shape = RoundedCornerShape(4.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        ),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CotyledonDiagramCanvas(shape = shape)
                            Text(
                                text = stringResource(shape.labelRes()),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }

            // Sélecteur deux premières vraies feuilles
            MonoSectionHeader(stringResource(Res.string.seedling_true_leaf_label))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TrueLeafTrait.entries.forEach { trait ->
                    val selected = selectedTrueLeaf == trait
                    FilterTabChip(
                        label = stringResource(trait.labelRes()),
                        selected = selected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTrueLeaf = if (selected) null else trait
                        },
                    )
                }
            }

            // Sélecteur tige / odeur
            MonoSectionHeader(stringResource(Res.string.seedling_stem_label))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StemOrScentTrait.entries.forEach { trait ->
                    val selected = selectedStem == trait
                    FilterTabChip(
                        label = stringResource(trait.labelRes()),
                        selected = selected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedStem = if (selected) null else trait
                        },
                    )
                }
            }

            if (uncertain) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                    color = SillonTheme.colors.alertContainer,
                    border = BorderStroke(1.dp, SillonTheme.colors.alert),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = SillonTheme.colors.onAlertContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(Res.string.seedling_uncertain_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = SillonTheme.colors.onAlertContainer,
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)

            MonoSectionHeader(stringResource(Res.string.seedling_results_label, matches.size))

            if (matches.isEmpty()) {
                Text(
                    text = stringResource(Res.string.seedling_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                matches.take(maxDisplayed).forEachIndexed { idx, profile ->
                    val confusable = remember(profile.id) { engine.confusableCounterparts(profile.id) }
                    SeedlingResultRow(
                        profile = profile,
                        languageCode = languageCode,
                        confusable = confusable,
                    )
                    if (idx < matches.take(maxDisplayed).lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)

            Text(
                text = stringResource(Res.string.seedling_model_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SeedlingResultRow(
    profile: SeedlingProfile,
    languageCode: String,
    confusable: List<SeedlingProfile>,
) {
    val isCrop = profile.kind == SeedlingKind.CROP
    val linkedVeg = profile.vegetableId?.let(VegetableCatalog::getById)
    val badgeBg = if (isCrop) MaterialTheme.colorScheme.primaryContainer else SillonTheme.colors.alertContainer
    val badgeFg = if (isCrop) MaterialTheme.colorScheme.onPrimaryContainer else SillonTheme.colors.onAlertContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        CotyledonDiagramCanvas(shape = profile.cotyledonShape)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.localizedName(languageCode),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = profile.latinName,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.5f)),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isCrop) Icons.Filled.Eco else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = stringResource(if (isCrop) Res.string.seedling_kind_crop else Res.string.seedling_kind_weed),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeFg,
                        )
                    }
                }
            }

            Text(
                text = profile.localizedTip(languageCode),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (linkedVeg != null) {
                Text(
                    text = stringResource(
                        Res.string.seedling_catalog_link,
                        linkedVeg.localizedName6(languageCode),
                        linkedVeg.tempGerminationMin,
                        linkedVeg.squareFootDensity,
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (confusable.isNotEmpty()) {
                Text(
                    text = stringResource(
                        Res.string.seedling_confusion_label,
                        confusable.take(3).joinToString(", ") { it.localizedName(languageCode) },
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FilterTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        shape = RoundedCornerShape(4.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun MonoSectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 0.08.em,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.semantics { heading() },
    )
}

private fun TrueLeafTrait.labelRes() = when (this) {
    TrueLeafTrait.ENTIRE -> Res.string.seedling_leaf_entire
    TrueLeafTrait.SERRATED -> Res.string.seedling_leaf_serrated
    TrueLeafTrait.LOBED -> Res.string.seedling_leaf_lobed
    TrueLeafTrait.FEATHERY -> Res.string.seedling_leaf_feathery
    TrueLeafTrait.LINEAR -> Res.string.seedling_leaf_linear
    TrueLeafTrait.HAIRY -> Res.string.seedling_leaf_hairy
}

private fun StemOrScentTrait.labelRes() = when (this) {
    StemOrScentTrait.NEUTRAL -> Res.string.seedling_stem_neutral
    StemOrScentTrait.REDDISH -> Res.string.seedling_stem_reddish
    StemOrScentTrait.AROMATIC -> Res.string.seedling_stem_aromatic
    StemOrScentTrait.MILKY_SAP -> Res.string.seedling_stem_milky
    StemOrScentTrait.HAIRY -> Res.string.seedling_stem_hairy
}

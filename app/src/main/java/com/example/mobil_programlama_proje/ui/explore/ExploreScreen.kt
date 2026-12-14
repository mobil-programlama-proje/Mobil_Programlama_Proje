package com.example.mobil_programlama_proje.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.local.entity.Category
import java.util.Locale

@Composable
fun ExploreHeader(
    areaLabel: String? = null,
    onRefresh: () -> Unit = { }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.explore_title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            if (areaLabel != null) {
                Text(
                    text = areaLabel,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        IconButton(onClick = onRefresh) {
            Text(
                text = "⟳",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Composable
fun HereBanner(placeName: String, onStartLesson: () -> Unit = { }) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(
                color = Color(0xFF6B3FA0),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.explore_here_label),
                color = Color.White,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = placeName,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        Button(
            onClick = onStartLesson,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF6B3FA0)
            )
        ) {
            Text(text = stringResource(R.string.explore_start_lesson))
        }
    }
}

@Composable
fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label) }
    )
}

@Composable
fun CategoryChipRow(
    selected: Category?,
    onSelect: (Category?) -> Unit
) {
    val options: List<Category?> = listOf(null) + Category.entries

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { category ->
            CategoryChip(
                label = if (category == null) {
                    stringResource(R.string.category_all)
                } else {
                    categoryLabel(category)
                },
                selected = category == selected,
                onClick = { onSelect(category) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CategoryChipRowPreview() {
    var selected by remember { mutableStateOf<Category?>(null) }
    CategoryChipRow(selected = selected, onSelect = { selected = it })
}

@Composable
fun PlaceCard(place: PlaceUi, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE3DFEA)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "📍")
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                val distance = formatDistance(place.distanceMeters)
                Text(
                    text = if (distance.isEmpty()) categoryLabel(place.category)
                    else categoryLabel(place.category) + " · " + distance,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            if (place.isVisited) {
                Text(
                    text = stringResource(R.string.explore_visited),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF6B3FA0),
                    modifier = Modifier
                        .background(
                            color = Color(0xFFEBDDF7),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "›",
                style = MaterialTheme.typography.titleLarge,
                color = Color.Gray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlaceCardPreview() {
    Column {
        PlaceCard(
            place = PlaceUi(1, "Yakutiye Medresesi", Category.HISTORIC, 350, true),
            onClick = { }
        )
        PlaceCard(
            place = PlaceUi(2, "Erzurum Arkeoloji Müzesi", Category.MUSEUM, 1900, false),
            onClick = { }
        )
    }
}

@Composable
fun ExploreContent(
    places: List<PlaceUi>,
    selectedCategory: Category?,
    areaLabel: String?,
    herePlace: PlaceUi?,
    onSelectCategory: (Category?) -> Unit,
    onPlaceClick: (PlaceUi) -> Unit,
    onAddPlaceClick: () -> Unit,
    isOffline: Boolean = false,
    refreshFailed: Boolean = false,
    onRefresh: () -> Unit = { },
    onStartLesson: (PlaceUi) -> Unit = { }
) {
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddPlaceClick) {
                Text(text = stringResource(R.string.explore_add_place))
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            ExploreHeader(areaLabel = areaLabel, onRefresh = onRefresh)
            if (herePlace != null) {
                HereBanner(
                    placeName = herePlace.name,
                    onStartLesson = { onStartLesson(herePlace) }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            CategoryChipRow(
                selected = selectedCategory,
                onSelect = onSelectCategory
            )
            if (isOffline) {
                OfflineBanner()
            } else if (refreshFailed) {
                OfflineBanner(message = stringResource(R.string.explore_refresh_failed_banner))
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (places.isEmpty()) {
                MessageBox(message = stringResource(R.string.explore_empty_category))
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(places) { place ->
                        PlaceCard(place = place, onClick = { onPlaceClick(place) })
                    }
                    item {
                        Text(
                            text = stringResource(R.string.explore_osm_attribution),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExploreContentPreview() {
    val allPlaces = listOf(
        PlaceUi(1, "Yakutiye Medresesi", Category.HISTORIC, 350, true),
        PlaceUi(2, "Lala Mustafa Paşa Camii", Category.HISTORIC, 420, false),
        PlaceUi(3, "Çifte Minareli Medrese", Category.HISTORIC, 650, false),
        PlaceUi(4, "Erzurum Arkeoloji Müzesi", Category.MUSEUM, 1900, false)
    )
    var selected by remember { mutableStateOf<Category?>(null) }

    ExploreContent(
        areaLabel = "Erzurum · Merkez",
        herePlace = allPlaces[0],
        places = if (selected == null) allPlaces else allPlaces.filter { it.category == selected },
        selectedCategory = selected,
        onSelectCategory = { selected = it },
        onPlaceClick = { },
        onAddPlaceClick = { }
    )
}

@Preview(showBackground = true)
@Composable
fun ExploreEmptyCategoryPreview() {
    ExploreScreenContent(
        state = ExploreUiState(
            areaLabel = "Erzurum · Merkez",
            selectedCategory = Category.PARK,
            places = emptyList()
        ),
        onSelectCategory = { },
        onPlaceClick = { },
        onAddPlaceClick = { },
        onGrantPermission = { }
    )
}

@Composable
fun categoryLabel(category: Category): String {
    val textId = when (category) {
        Category.HISTORIC -> R.string.category_historic
        Category.MUSEUM -> R.string.category_museum
        Category.CAFE -> R.string.category_cafe
        Category.PARK -> R.string.category_park
        Category.TRANSPORT -> R.string.category_transport
        Category.SHOP -> R.string.category_shop
        Category.CAMPUS -> R.string.category_campus
    }
    return stringResource(textId)
}

fun formatDistance(meters: Int?): String {
    if (meters == null) return ""
    return if (meters < 1000) {
        "$meters m"
    } else {
        String.format(Locale.forLanguageTag("tr-TR"), "%.1f km", meters / 1000.0)
    }
}

@Composable
fun MessageBox(
    message: String,
    buttonText: String? = null,
    onButtonClick: () -> Unit = { }
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            textAlign = TextAlign.Center
        )
        if (buttonText != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onButtonClick) {
                Text(text = buttonText)
            }
        }
    }
}

@Composable
fun OfflineBanner(message: String = stringResource(R.string.explore_offline_banner)) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF6B3FA0),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(
                color = Color(0xFFEBDDF7),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    )
}

@Composable
fun ExploreScreenContent(
    state: ExploreUiState,
    onSelectCategory: (Category?) -> Unit,
    onPlaceClick: (PlaceUi) -> Unit,
    onAddPlaceClick: () -> Unit,
    onGrantPermission: () -> Unit,
    onRefresh: () -> Unit = { },
    onStartLesson: (PlaceUi) -> Unit = { }
) {
    when {
        state.needsLocationPermission -> Column {
            ExploreHeader(areaLabel = state.areaLabel, onRefresh = onRefresh)
            MessageBox(
                message = stringResource(R.string.explore_permission_message),
                buttonText = stringResource(R.string.explore_permission_button),
                onButtonClick = onGrantPermission
            )
        }

        state.isLoading -> Column {
            ExploreHeader(areaLabel = state.areaLabel, onRefresh = onRefresh)
            MessageBox(message = stringResource(R.string.explore_loading))
        }

        state.places.isEmpty() && state.selectedCategory == null && state.isOffline -> Column {
            ExploreHeader(areaLabel = state.areaLabel, onRefresh = onRefresh)
            MessageBox(message = stringResource(R.string.explore_offline))
        }

        state.places.isEmpty() && state.selectedCategory == null -> Column {
            ExploreHeader(areaLabel = state.areaLabel, onRefresh = onRefresh)
            MessageBox(message = stringResource(R.string.explore_empty))
        }

        else -> ExploreContent(
            places = state.places,
            selectedCategory = state.selectedCategory,
            areaLabel = state.areaLabel,
            herePlace = state.herePlace,
            onSelectCategory = onSelectCategory,
            onPlaceClick = onPlaceClick,
            onAddPlaceClick = onAddPlaceClick,
            isOffline = state.isOffline,
            refreshFailed = state.refreshFailed,
            onRefresh = onRefresh,
            onStartLesson = onStartLesson
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExploreLoadingPreview() {
    ExploreScreenContent(
        state = ExploreUiState(isLoading = true),
        onSelectCategory = { },
        onPlaceClick = { },
        onAddPlaceClick = { },
        onGrantPermission = { }
    )
}

@Preview(showBackground = true)
@Composable
fun ExplorePermissionPreview() {
    ExploreScreenContent(
        state = ExploreUiState(needsLocationPermission = true),
        onSelectCategory = { },
        onPlaceClick = { },
        onAddPlaceClick = { },
        onGrantPermission = { }
    )
}

@Preview(showBackground = true)
@Composable
fun ExploreOfflinePreview() {
    ExploreScreenContent(
        state = ExploreUiState(isOffline = true),
        onSelectCategory = { },
        onPlaceClick = { },
        onAddPlaceClick = { },
        onGrantPermission = { }
    )
}

@Preview(showBackground = true)
@Composable
fun ExploreOfflineBannerPreview() {
    ExploreScreenContent(
        state = ExploreUiState(
            areaLabel = "Erzurum · Merkez",
            isOffline = true,
            places = listOf(
                PlaceUi(1, "Yakutiye Medresesi", Category.HISTORIC, 350, false),
                PlaceUi(2, "Erzurum Arkeoloji Müzesi", Category.MUSEUM, 1900, false)
            )
        ),
        onSelectCategory = { },
        onPlaceClick = { },
        onAddPlaceClick = { },
        onGrantPermission = { }
    )
}

@Preview(showBackground = true)
@Composable
fun ExploreEmptyPreview() {
    ExploreScreenContent(
        state = ExploreUiState(),
        onSelectCategory = { },
        onPlaceClick = { },
        onAddPlaceClick = { },
        onGrantPermission = { }
    )
}

@Preview(showBackground = true)
@Composable
fun ExploreNoHerePreview() {
    ExploreScreenContent(
        state = ExploreUiState(
            areaLabel = "Erzurum · Merkez",
            herePlace = null,
            places = listOf(
                PlaceUi(1, "Yakutiye Medresesi", Category.HISTORIC, 350, false),
                PlaceUi(2, "Erzurum Arkeoloji Müzesi", Category.MUSEUM, 1900, false)
            )
        ),
        onSelectCategory = { },
        onPlaceClick = { },
        onAddPlaceClick = { },
        onGrantPermission = { }
    )
}
package com.example.mobil_programlama_proje.ui.passport

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.ui.explore.MessageBox
import com.example.mobil_programlama_proje.ui.theme.Mobil_Programlama_ProjeTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.TextButton

// Diğer ekranlarla aynı ölçü ve renkler
private val Accent = Color(0xFF6B3FA0)
private val CardBorder = Color(0xFFE3DFEA)
private val DashedBorder = Color(0xFFC9C2D3)
private val ExploreCircle = Color(0xFFEDE9F2)
private val ScreenPadding = 20.dp
private val CardShape = RoundedCornerShape(16.dp)
private val StampShape = RoundedCornerShape(18.dp)

/** Kategoriye göre mühür rengi. */
fun stampColor(category: Category): Color = when (category) {
    Category.HISTORIC -> Color(0xFF9A5B13)
    Category.MUSEUM -> Color(0xFF33428F)
    Category.CAFE -> Color(0xFF8A3B12)
    Category.PARK -> Color(0xFF1E6B3F)
    Category.TRANSPORT -> Color(0xFF0E6655)
    Category.SHOP -> Color(0xFF8E2B6B)
    Category.CAMPUS -> Accent
}

/** İlk ziyaret tarihi: "23 Ara". */
fun formatStampDate(millis: Long): String =
    SimpleDateFormat("d MMM", Locale.forLanguageTag("tr-TR")).format(Date(millis))

/** Başlık: "Pasaport" ve alt yazısı. */
/** Başlık: "Pasaport", alt yazısı ve sağda "Çıkış yap". */
@Composable
fun PassportHeader(onSignOut: () -> Unit) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.passport_title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.passport_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
        TextButton(onClick = onSignOut) {
            Text(text = stringResource(R.string.passport_sign_out), color = Accent)
        }
    }
}

/** Sayı kartı: "3 ziyaret edilen yer" (dolu mor) ya da "24 öğrenilen kelime" (beyaz). */
@Composable
fun PassportStatCard(
    value: Int,
    label: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = if (highlighted) Accent else Color.White),
        border = if (highlighted) null else BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = if (highlighted) Color.White.copy(alpha = 0.85f) else Color.Gray
            )
        }
    }
}

/** Tek bir damga: eğik yuvarlak mühür, yer adı, "23 Ara · 8 kelime". */
@Composable
fun StampCard(stamp: StampUi, onClick: () -> Unit) {
    val color = stampColor(stamp.category)
    // Her damga biraz farklı açıyla basılmış gibi dursun (-8° ile +8° arası, yere göre sabit)
    val tilt = ((stamp.placeId % 5) - 2) * 4f

    Card(
        onClick = onClick,
        shape = StampShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .rotate(tilt)
                    .border(width = 2.5.dp, color = color, shape = CircleShape)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_stamp_place),
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = stamp.placeName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(
                    R.string.passport_stamp_info,
                    formatStampDate(stamp.firstVisitAt),
                    stamp.wordCount
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

/** Kesik çizgili "Yeni bir yer keşfet" kutusu. */
@Composable
fun ExploreNewPlaceTile(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .drawBehind {
                drawRoundRect(
                    color = DashedBorder,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                    ),
                    cornerRadius = CornerRadius(18.dp.toPx())
                )
            }
            .clip(StampShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .background(ExploreCircle, CircleShape)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_explore),
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = stringResource(R.string.passport_explore_new),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

/** Pasaport ekranının tamamı. Durumu ViewModel verir, dokunmaları yukarı bildirir. */
@Composable
fun PassportScreenContent(
    state: PassportUiState,
    onStampClick: (Long) -> Unit,
    onExploreClick: () -> Unit,
    onSignOut: () -> Unit
) {
    when {
        state.isLoading -> Column(modifier = Modifier.padding(horizontal = ScreenPadding)) {PassportHeader(onSignOut = onSignOut)
            MessageBox(message = stringResource(R.string.passport_loading))
        }

        state.stamps.isEmpty() -> Column(modifier = Modifier.padding(horizontal = ScreenPadding)) {
            PassportHeader(onSignOut = onSignOut)
            MessageBox(
                message = stringResource(R.string.passport_empty),
                buttonText = stringResource(R.string.passport_empty_button),
                onButtonClick = onExploreClick
            )
        }

        else -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { PassportHeader(onSignOut = onSignOut) }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PassportStatCard(
                        value = state.visitedCount,
                        label = stringResource(R.string.passport_visited),
                        highlighted = true,
                        modifier = Modifier.weight(1f)
                    )
                    PassportStatCard(
                        value = state.wordCount,
                        label = stringResource(R.string.passport_words),
                        highlighted = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.passport_stamps),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(state.stamps, key = { it.placeId }) { stamp ->
                StampCard(stamp = stamp, onClick = { onStampClick(stamp.placeId) })
            }

            item { ExploreNewPlaceTile(onClick = onExploreClick) }
        }
    }
}

// ---------- Önizlemeler ----------

private const val DAY_MS = 24 * 60 * 60 * 1000L
private val now = System.currentTimeMillis()

private val previewState = PassportUiState(
    visitedCount = 4,
    wordCount = 24,
    stamps = listOf(
        StampUi(1, "Yakutiye Medresesi", Category.HISTORIC, now - 5 * DAY_MS, 8),
        StampUi(2, "Çifte Minareli Medrese", Category.HISTORIC, now - 3 * DAY_MS, 9),
        StampUi(3, "Erzurum Arkeoloji Müzesi", Category.MUSEUM, now - 2 * DAY_MS, 7),
        StampUi(4, "Kampüs Kafe", Category.CAFE, now - DAY_MS, 0)
    ),
    isLoading = false
)

@Composable
private fun PreviewPassport(state: PassportUiState) {
    Mobil_Programlama_ProjeTheme {
        PassportScreenContent(state = state, onStampClick = { }, onExploreClick = { }, onSignOut = { })
    }
}

@Preview(showBackground = true, name = "Damgalar")
@Composable
fun PassportFullPreview() = PreviewPassport(previewState)

@Preview(showBackground = true, name = "Boş")
@Composable
fun PassportEmptyPreview() = PreviewPassport(PassportUiState(isLoading = false))

@Preview(showBackground = true, name = "Yükleniyor")
@Composable
fun PassportLoadingPreview() = PreviewPassport(PassportUiState())
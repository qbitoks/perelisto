package app.folio.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.folio.core.designsystem.BookCover
import app.folio.core.designsystem.Folio
import app.folio.core.designsystem.FolioType
import app.folio.core.designsystem.components.AdaptiveWidth
import app.folio.core.designsystem.components.centeredMaxWidth

/** Horizontal filter pill strip under the Library Large Title. */
@Composable
internal fun LibraryFilterRow(
    selected: LibraryFilter,
    onSelect: (LibraryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Folio.colors
    val filters = listOf(
        LibraryFilter.All to R.string.filter_all,
        LibraryFilter.Reading to R.string.filter_reading,
        LibraryFilter.New to R.string.filter_new,
        LibraryFilter.Finished to R.string.filter_finished,
        LibraryFilter.Series to R.string.filter_series,
    )
    LazyRow(
        modifier = modifier.padding(bottom = 6.dp),
        contentPadding = PaddingValues(horizontal = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(filters, key = { it.first.name }) { (filter, labelRes) ->
            val active = filter == selected
            Text(
                stringResource(labelRes),
                style = FolioType.subheadline.copy(fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium),
                color = if (active) c.background else c.label,
                maxLines = 1,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (active) c.label else c.fill)
                    .clickable { onSelect(filter) }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

/** One series group row showing a stacked cover preview, series name, author and count. */
@Composable
internal fun SeriesRow(
    group: SeriesGroup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Folio.colors
    val lead = group.books.first()
    Column(modifier.centeredMaxWidth(AdaptiveWidth.List).padding(start = 32.dp, end = 24.dp)) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(56.dp).height(78.dp), contentAlignment = Alignment.CenterStart) {
                if (group.books.size > 1) {
                    Box(
                        Modifier
                            .offset(x = 6.dp)
                            .width(46.dp)
                            .height(68.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(c.fill)
                            .border(0.5.dp, c.separator, RoundedCornerShape(3.dp)),
                    )
                }
                BookCover(
                    lead.title,
                    lead.author,
                    lead.cover,
                    Modifier.width(50.dp).heightIn(max = 76.dp),
                    elevation = 4.dp,
                    naturalAspect = true,
                )
            }
            Column(Modifier.weight(1f).padding(start = 16.dp, end = 8.dp)) {
                Text(group.name, style = FolioType.headline, color = c.label, maxLines = 2, overflow = TextOverflow.Ellipsis)
                group.author?.let { author ->
                    Text(author, style = FolioType.subheadline, color = c.secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    pluralStringResource(R.plurals.series_books_count, group.books.size, group.books.size),
                    style = FolioType.footnote,
                    color = c.tertiaryLabel,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = c.tertiaryLabel, modifier = Modifier.size(22.dp))
        }
        HorizontalDivider(color = c.separator, thickness = 0.5.dp)
    }
}

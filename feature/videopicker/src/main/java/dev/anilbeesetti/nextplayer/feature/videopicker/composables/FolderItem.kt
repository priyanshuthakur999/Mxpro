package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.anilbeesetti.nextplayer.core.common.Utils
import dev.anilbeesetti.nextplayer.core.model.ApplicationPreferences
import dev.anilbeesetti.nextplayer.core.model.Folder
import dev.anilbeesetti.nextplayer.core.model.MediaLayoutMode
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.NextSegmentedListItem
import dev.anilbeesetti.nextplayer.core.ui.theme.FolderCardStyle
import dev.anilbeesetti.nextplayer.core.ui.theme.NextPlayerTheme
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState

@Composable
fun FolderItem(
    folder: Folder,
    isRecentlyPlayedFolder: Boolean,
    preferences: ApplicationPreferences,
    modifier: Modifier = Modifier,
    isFirstItem: Boolean = false,
    isLastItem: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    loadThumbnails: suspend (Folder, Int) -> List<String> = { _, _ -> emptyList() },
) {
    val style = StyleState.folderCardStyle
    if (style == FolderCardStyle.POSTER || style == FolderCardStyle.COLLAGE) {
        FolderCoverItem(
            folder = folder,
            isRecentlyPlayedFolder = isRecentlyPlayedFolder,
            preferences = preferences,
            collage = style == FolderCardStyle.COLLAGE,
            modifier = modifier,
            selected = selected,
            onClick = onClick,
            onLongClick = onLongClick,
            loadThumbnails = loadThumbnails,
        )
        return
    }
    val compact = style == FolderCardStyle.COMPACT
    when (preferences.mediaLayoutMode) {
        MediaLayoutMode.LIST -> FolderListItem(
            folder = folder,
            isRecentlyPlayedFolder = isRecentlyPlayedFolder,
            preferences = preferences,
            compact = compact,
            modifier = modifier,
            isFirstItem = isFirstItem,
            isLastItem = isLastItem,
            selected = selected,
            onClick = onClick,
            onLongClick = onLongClick,
        )

        MediaLayoutMode.GRID -> FolderGridItem(
            folder = folder,
            isRecentlyPlayedFolder = isRecentlyPlayedFolder,
            preferences = preferences,
            compact = compact,
            modifier = modifier,
            isFirstItem = isFirstItem,
            isLastItem = isLastItem,
            selected = selected,
            onClick = onClick,
            onLongClick = onLongClick,
        )
    }
}

@OptIn(
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
private fun FolderListItem(
    folder: Folder,
    isRecentlyPlayedFolder: Boolean,
    preferences: ApplicationPreferences,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
    isFirstItem: Boolean = false,
    isLastItem: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    NextSegmentedListItem(
        modifier = modifier,
        selected = selected,
        contentPadding = PaddingValues(if (compact) 4.dp else 8.dp),
        colors = ListItemDefaults.segmentedColors(
            contentColor = if (isRecentlyPlayedFolder && preferences.markLastPlayedMedia) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.colors().contentColor
            },
            supportingContentColor = if (isRecentlyPlayedFolder &&
                preferences.markLastPlayedMedia
            ) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.colors().supportingContentColor
            },
            selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f),
        ),
        isFirstItem = isFirstItem,
        isLastItem = isLastItem,
        onClick = onClick,
        onLongClick = onLongClick,
        leadingContent = {
            Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.folder_thumb),
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .width(
                            width = if (compact) 44.dp else min(
                                90.dp,
                                b =
                                    LocalConfiguration.current.screenWidthDp.dp * 0.3f,
                            ),
                        )
                        .aspectRatio(ratio = 20 / 17f),
                )

                if (preferences.showFolderDurationField) {
                    InfoChip(
                        text = Utils.formatDurationMillis(folder.totalDuration),
                        modifier = Modifier
                            .padding(5.dp)
                            .padding(bottom = 3.dp)
                            .align(Alignment.BottomEnd),
                        backgroundColor = Color.Black.copy(alpha = 0.6f),
                        contentColor = Color.White,
                        shape = MaterialTheme.shapes.extraSmall,
                    )
                }

                if (folder.newVideosCount > 0) {
                    NewVideosCountBadge(
                        count = folder.newVideosCount,
                        modifier = Modifier.align(Alignment.TopEnd),
                    )
                }
            }
        },
        content = {
            Text(
                text = folder.name,
                maxLines = if (compact) 1 else 2,
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            if (compact) FolderCompactSummary(folder = folder) else Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (preferences.showPathField) {
                    Text(
                        text = folder.path.substringBeforeLast(delimiter = "/"),
                        maxLines = 2,
                        style = MaterialTheme.typography.bodySmall,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (folder.videosCount > 0) {
                        InfoChip(
                            text = "${folder.videosCount} " +
                                stringResource(
                                    id =
                                        R.string.video.takeIf { folder.videosCount == 1 }
                                            ?: R.string.videos,
                                ),
                        )
                    }
                    if (folder.foldersCount > 0) {
                        InfoChip(
                            text = "${folder.foldersCount} " +
                                stringResource(
                                    id =
                                        R.string.folder.takeIf { folder.foldersCount == 1 }
                                            ?: R.string.folders,
                                ),
                        )
                    }
                    if (preferences.showSizeField) {
                        InfoChip(text = Utils.formatFileSize(folder.totalSize))
                    }
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FolderGridItem(
    folder: Folder,
    isRecentlyPlayedFolder: Boolean,
    preferences: ApplicationPreferences,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
    isFirstItem: Boolean = false,
    isLastItem: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    NextSegmentedListItem(
        modifier = modifier.width(IntrinsicSize.Min),
        selected = selected,
        contentPadding = PaddingValues(8.dp),
        colors = ListItemDefaults.segmentedColors(
            contentColor = if (isRecentlyPlayedFolder && preferences.markLastPlayedMedia) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.segmentedColors().contentColor
            },
            supportingContentColor = if (isRecentlyPlayedFolder &&
                preferences.markLastPlayedMedia
            ) {
                MaterialTheme.colorScheme.primary
            } else {
                ListItemDefaults.colors().supportingContentColor
            },
            selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f),
        ),
        isFirstItem = isFirstItem,
        isLastItem = isLastItem,
        onClick = onClick,
        onLongClick = onLongClick,
        content = {
            Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    Icon(
                        imageVector = ImageVector.vectorResource(id = R.drawable.folder_thumb),
                        contentDescription = "",
                        tint = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .width(
                                width = if (compact) 56.dp else min(
                                    90.dp,
                                    b =
                                        LocalConfiguration.current.screenWidthDp.dp * 0.3f,
                                ),
                            )
                            .aspectRatio(ratio = 20 / 17f),
                    )

                    if (preferences.showFolderDurationField) {
                        InfoChip(
                            text = Utils.formatDurationMillis(folder.totalDuration),
                            modifier = Modifier
                                .padding(5.dp)
                                .padding(bottom = 3.dp)
                                .align(Alignment.BottomEnd),
                            backgroundColor = Color.Black.copy(alpha = 0.6f),
                            contentColor = Color.White,
                            shape = MaterialTheme.shapes.extraSmall,
                        )
                    }

                    if (folder.newVideosCount > 0) {
                        NewVideosCountBadge(
                            count = folder.newVideosCount,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = folder.name,
                        maxLines = if (compact) 1 else 2,
                        style = MaterialTheme.typography.titleMedium,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isRecentlyPlayedFolder && preferences.markLastPlayedMedia) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            ListItemDefaults.colors().contentColor
                        },
                        textAlign = TextAlign.Center,
                    )
                    val mediaCount = if (folder.videosCount > 0) {
                        "${folder.videosCount} " +
                            stringResource(
                                id =
                                    R.string.video.takeIf {
                                        folder.videosCount == 1
                                    } ?: R.string.videos,
                            )
                    } else {
                        null
                    }
                    val folderCount = if (folder.foldersCount > 0) {
                        "${folder.foldersCount} " +
                            stringResource(
                                id =
                                    R.string.folder.takeIf { folder.foldersCount == 1 }
                                        ?: R.string.folders,
                            )
                    } else {
                        null
                    }

                    Text(
                        text = buildString {
                            mediaCount?.let {
                                append(it)
                                folderCount?.let {
                                    append(", ")
                                    append("\u00A0")
                                }
                            }
                            folderCount?.let { append(it) }
                        },
                        maxLines = 2,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Normal,
                        ),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
    )
}

/** Rounded badge showing the full number of new videos inside a folder. */
@Composable
private fun NewVideosCountBadge(count: Int, modifier: Modifier = Modifier) {
    require(value = count > 0) {
        "NewVideosCountBadge should only be shown for a positive count, was $count"
    }

    val description = pluralStringResource(
        R.plurals.new_videos_count,
        count = count,
        count,
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 20.dp)
            .height(20.dp)
            .clip(shape = CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .semantics { contentDescription = description }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
            ),
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@PreviewLightDark
@Composable
fun FolderItemRecentlyPlayedPreview() {
    NextPlayerTheme {
        FolderListItem(
            folder = Folder.sample,
            preferences = ApplicationPreferences(),
            isRecentlyPlayedFolder = true,
        )
    }
}

@PreviewLightDark
@Composable
fun FolderItemPreview() {
    NextPlayerTheme {
        FolderListItem(
            folder = Folder.sample,
            preferences = ApplicationPreferences(),
            isRecentlyPlayedFolder = false,
        )
    }
}

@PreviewLightDark
@Composable
fun FolderGridViewPreview() {
    NextPlayerTheme {
        FolderGridItem(
            folder = Folder.sample,
            preferences = ApplicationPreferences(),
            isRecentlyPlayedFolder = true,
        )
    }
}

@PreviewLightDark
@Composable
fun FolderItemWithNewVideosPreview() {
    NextPlayerTheme {
        FolderListItem(
            folder = Folder.sample.copy(newVideosCount = 3),
            preferences = ApplicationPreferences(),
            isRecentlyPlayedFolder = false,
        )
    }
}

@PreviewLightDark
@Composable
fun FolderGridItemWithNewVideosOverflowPreview() {
    NextPlayerTheme {
        FolderGridItem(
            folder = Folder.sample.copy(newVideosCount = 42),
            preferences = ApplicationPreferences(),
            isRecentlyPlayedFolder = false,
        )
    }
}

@Composable
private fun FolderCompactSummary(folder: Folder) {
    val text = when {
        folder.videosCount > 0 -> "${folder.videosCount} " +
            stringResource(
                id = R.string.video.takeIf { folder.videosCount == 1 } ?: R.string.videos,
            )

        folder.foldersCount > 0 -> "${folder.foldersCount} " +
            stringResource(
                id = R.string.folder.takeIf { folder.foldersCount == 1 } ?: R.string.folders,
            )

        else -> ""
    }
    Text(
        text = text,
        maxLines = 1,
        style = MaterialTheme.typography.bodySmall,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun rememberFolderThumbnails(
    folder: Folder,
    count: Int,
    enabled: Boolean,
    load: suspend (Folder, Int) -> List<String>,
): List<String> {
    var uris by remember(folder.path, folder.videosCount, count) {
        mutableStateOf(emptyList<String>())
    }
    LaunchedEffect(folder.path, folder.videosCount, count, enabled) {
        uris = if (enabled) load(folder, count) else emptyList()
    }
    return uris
}

@Composable
private fun FolderThumb(uri: String, modifier: Modifier = Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(context = LocalContext.current)
            .data(uri)
            .crossfade(enable = true)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

/** One to four cover thumbnails fitted together: single, side by side, one big + two, or 2x2. */
@Composable
private fun FolderCollage(uris: List<String>, modifier: Modifier = Modifier) {
    val gap = 2.dp
    when (uris.size) {
        1 -> FolderThumb(uri = uris[0], modifier = modifier.fillMaxSize())

        2 -> Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            uris.forEach { uri ->
                FolderThumb(uri = uri, modifier = Modifier.weight(1f).fillMaxHeight())
            }
        }

        3 -> Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(gap)) {
            FolderThumb(uri = uris[0], modifier = Modifier.weight(1f).fillMaxHeight())
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                FolderThumb(uri = uris[1], modifier = Modifier.weight(1f).fillMaxWidth())
                FolderThumb(uri = uris[2], modifier = Modifier.weight(1f).fillMaxWidth())
            }
        }

        else -> Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    for (column in 0..1) {
                        FolderThumb(
                            uri = uris[row * 2 + column],
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Cover style folder card. Poster: one big cover with the name on top of it. Collage: up to four
 * thumbnails together with the name below. In the grid layout the cards are tall (poster) or square
 * (collage); in the list layout they are full-width 16:9 cards.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderCoverItem(
    folder: Folder,
    isRecentlyPlayedFolder: Boolean,
    preferences: ApplicationPreferences,
    collage: Boolean,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    loadThumbnails: suspend (Folder, Int) -> List<String> = { _, _ -> emptyList() },
) {
    val isGrid = preferences.mediaLayoutMode == MediaLayoutMode.GRID
    val uris = rememberFolderThumbnails(
        folder = folder,
        count = if (collage) COLLAGE_THUMBNAILS else 1,
        enabled = preferences.showThumbnailField,
        load = loadThumbnails,
    )
    val shape = StyleState.thumbnailCorner.let { radius ->
        if (radius < 0f) MaterialTheme.shapes.medium else RoundedCornerShape(radius.dp)
    }
    val highlight = isRecentlyPlayedFolder && preferences.markLastPlayedMedia
    val aspect = when {
        !isGrid -> 16f / 9f
        collage -> 1f
        else -> 3f / 4f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio = aspect)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            if (uris.isEmpty()) {
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.folder_thumb),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(fraction = 0.5f)
                        .aspectRatio(ratio = 20 / 17f),
                )
            } else {
                FolderCollage(uris = uris.take(if (collage) COLLAGE_THUMBNAILS else 1))
            }
            if (!collage) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                                startY = 0f,
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(10.dp),
                ) {
                    Text(
                        text = folder.name,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    FolderCoverCount(folder = folder, color = Color.White.copy(alpha = 0.8f))
                }
            }
            if (preferences.showFolderDurationField) {
                InfoChip(
                    text = Utils.formatDurationMillis(folder.totalDuration),
                    modifier = Modifier
                        .padding(6.dp)
                        .align(if (collage) Alignment.BottomEnd else Alignment.TopStart),
                    backgroundColor = Color.Black.copy(alpha = 0.6f),
                    contentColor = Color.White,
                    shape = MaterialTheme.shapes.extraSmall,
                )
            }
            if (folder.newVideosCount > 0) {
                NewVideosCountBadge(
                    count = folder.newVideosCount,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                )
            }
            if (highlight || selected) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
                            } else {
                                Color.Transparent
                            },
                        )
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = shape,
                        ),
                )
            }
        }
        if (collage) {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = folder.name,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (highlight) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                FolderCoverCount(
                    folder = folder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FolderCoverCount(folder: Folder, color: Color) {
    val text = when {
        folder.videosCount > 0 -> "${folder.videosCount} " +
            stringResource(
                id = R.string.video.takeIf { folder.videosCount == 1 } ?: R.string.videos,
            )

        folder.foldersCount > 0 -> "${folder.foldersCount} " +
            stringResource(
                id = R.string.folder.takeIf { folder.foldersCount == 1 } ?: R.string.folders,
            )

        else -> return
    }
    Text(
        text = text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.bodySmall,
        color = color,
    )
}

private const val COLLAGE_THUMBNAILS = 4

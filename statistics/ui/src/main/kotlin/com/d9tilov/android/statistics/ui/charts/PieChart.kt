package com.d9tilov.android.statistics.ui.charts

import android.content.Context
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import com.d9tilov.android.core.constants.UiConstants.DEGREES_IN_CIRCLE
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import com.d9tilov.android.statistics.ui.extensions.getAngleInDegree
import com.d9tilov.android.statistics.ui.extensions.isDegreeBetween
import com.d9tilov.android.statistics.ui.extensions.isInsideCircle
import com.d9tilov.android.statistics.ui.model.chart.Pie
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val UNSELECTED_PIE_ALPHA = 0.8f
private const val MIN_PERCENT_TO_SHOW_LABEL = 0.05f
private const val LABEL_RADIUS_PART = 0.7f
private const val ANIMATION_DURATION = 500
private const val ID_RANGE = 999999
private const val INNER_RADIUS = 0.6f

private fun DrawScope.drawSeparatorLine(
    angleInDegrees: Double,
    currentRadius: Float,
    drawStyle: DrawStyle,
    center: Offset,
    colorBackground: Color,
    separatorWidth: Float,
) {
    val separatorAngleRad = Math.toRadians(angleInDegrees)

    val (separatorStart, separatorEnd) =
        if (drawStyle is Stroke) {
            val strokeWidth = drawStyle.width
            val innerRadius = currentRadius - strokeWidth / 2
            val outerRadius = currentRadius + strokeWidth / 2
            val startX = center.x + innerRadius * kotlin.math.cos(separatorAngleRad).toFloat()
            val startY = center.y + innerRadius * kotlin.math.sin(separatorAngleRad).toFloat()
            val endX = center.x + outerRadius * kotlin.math.cos(separatorAngleRad).toFloat()
            val endY = center.y + outerRadius * kotlin.math.sin(separatorAngleRad).toFloat()
            Offset(startX, startY) to Offset(endX, endY)
        } else {
            val endX = center.x + currentRadius * kotlin.math.cos(separatorAngleRad).toFloat()
            val endY = center.y + currentRadius * kotlin.math.sin(separatorAngleRad).toFloat()
            center to Offset(endX, endY)
        }

    drawLine(
        color = colorBackground,
        start = separatorStart,
        end = separatorEnd,
        strokeWidth = separatorWidth,
    )
}

@Composable
fun PieChart(
    modifier: Modifier = Modifier,
    data: List<Pie>,
    centerLabel: String = "",
    spaceDegree: Float = 0f,
    onPieClick: (Pie) -> Unit = {},
    selectedScale: Float = 1.1f,
    selectedPaddingDegree: Float = 5f,
    colorAnimEnterSpec: AnimationSpec<Color> = tween(ANIMATION_DURATION),
    scaleAnimEnterSpec: AnimationSpec<Float> = tween(ANIMATION_DURATION),
    spaceDegreeAnimEnterSpec: AnimationSpec<Float> = tween(ANIMATION_DURATION),
    colorAnimExitSpec: AnimationSpec<Color> = colorAnimEnterSpec,
    scaleAnimExitSpec: AnimationSpec<Float> = scaleAnimEnterSpec,
    spaceDegreeAnimExitSpec: AnimationSpec<Float> = spaceDegreeAnimEnterSpec,
    style: Pie.Style = Pie.Style.Fill,
) {
    require(data.none { it.data < 0f }) { "Data must be at least 0" }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pieChartCenter by remember {
        mutableStateOf(Offset.Zero)
    }

    var details by remember {
        mutableStateOf(emptyList<PieDetails>())
    }
    val pieces =
        remember {
            mutableListOf<PiePiece>()
        }

    val pathMeasure =
        remember {
            PathMeasure()
        }
    LaunchedEffect(data) {
        details = updatePieDetails(data, details, context)
    }
    LaunchedEffect(details) {
        details.forEach { detail ->
            scope.animatePieDetail(
                detail = detail,
                context = context,
                selectedScale = selectedScale,
                selectedPaddingDegree = selectedPaddingDegree,
                colorAnimEnterSpec = colorAnimEnterSpec,
                scaleAnimEnterSpec = scaleAnimEnterSpec,
                spaceDegreeAnimEnterSpec = spaceDegreeAnimEnterSpec,
                colorAnimExitSpec = colorAnimExitSpec,
                scaleAnimExitSpec = scaleAnimExitSpec,
                spaceDegreeAnimExitSpec = spaceDegreeAnimExitSpec,
            )
        }
    }
    val colorPrimary = MaterialTheme.colorScheme.primary
    val colorSecondary = MaterialTheme.colorScheme.secondary
    val colorBackground = MaterialTheme.colorScheme.background
    val labelTextSize =
        with(androidx.compose.ui.platform.LocalDensity.current) {
            dimensionResource(com.d9tilov.android.designsystem.R.dimen.pie_label_text_size).toPx()
        }
    val separatorWidth =
        with(androidx.compose.ui.platform.LocalDensity.current) {
            dimensionResource(com.d9tilov.android.designsystem.R.dimen.pie_separator_width).toPx()
        }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (centerLabel.isNotEmpty()) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleMedium,
                color = colorSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(
                modifier = Modifier.height(dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small)),
            )
        }

        Canvas(
            modifier =
                Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val angleInDegree =
                                getAngleInDegree(
                                    touchTapOffset = offset,
                                    pieceOffset = pieChartCenter,
                                )

                            pieces
                                .firstOrNull { piece ->
                                    isDegreeBetween(angleInDegree, piece.startFromDegree, piece.endToDegree) &&
                                        isInsideCircle(offset, pieChartCenter, piece.radius)
                                }?.let {
                                    val (id, _) = it
                                    details
                                        .find { it.id == id }
                                        ?.let {
                                            onPieClick(it.pie)
                                        }
                                }
                        }
                    },
        ) {
            pieChartCenter = center

            drawPieChart(
                data = data,
                details = details,
                pieces = pieces,
                pathMeasure = pathMeasure,
                style = style,
                spaceDegree = spaceDegree,
                colorPrimary = colorPrimary,
                colorBackground = colorBackground,
                separatorWidth = separatorWidth,
                labelTextSize = labelTextSize,
            )
        }
    }
}

private fun updatePieDetails(
    data: List<Pie>,
    previousDetails: List<PieDetails>,
    context: Context,
): List<PieDetails> =
    data.mapIndexed { index, pie ->
        previousDetails.getOrNull(index)?.copy(pie = pie)
            ?: PieDetails(pie = pie, color = Animatable(Color(ContextCompat.getColor(context, pie.color))))
    }

private fun CoroutineScope.animatePieDetail(
    detail: PieDetails,
    context: Context,
    selectedScale: Float,
    selectedPaddingDegree: Float,
    colorAnimEnterSpec: AnimationSpec<Color>,
    scaleAnimEnterSpec: AnimationSpec<Float>,
    spaceDegreeAnimEnterSpec: AnimationSpec<Float>,
    colorAnimExitSpec: AnimationSpec<Color>,
    scaleAnimExitSpec: AnimationSpec<Float>,
    spaceDegreeAnimExitSpec: AnimationSpec<Float>,
) {
    if (detail.pie.selected) {
        launch {
            detail.color.animateTo(
                Color(ContextCompat.getColor(context, detail.pie.color)).copy(alpha = UNSELECTED_PIE_ALPHA),
                animationSpec = detail.pie.colorAnimEnterSpec ?: colorAnimEnterSpec,
            )
        }
        launch {
            detail.scale.animateTo(
                detail.pie.selectedScale ?: selectedScale,
                animationSpec = detail.pie.scaleAnimEnterSpec ?: scaleAnimEnterSpec,
            )
        }
        launch {
            detail.space.animateTo(
                detail.pie.selectedPaddingDegree ?: selectedPaddingDegree,
                animationSpec = detail.pie.spaceDegreeAnimEnterSpec ?: spaceDegreeAnimEnterSpec,
            )
        }
    } else {
        launch {
            detail.color.animateTo(
                Color(ContextCompat.getColor(context, detail.pie.color)),
                animationSpec = detail.pie.colorAnimExitSpec ?: colorAnimExitSpec,
            )
        }
        launch {
            detail.scale.animateTo(
                1f,
                animationSpec = detail.pie.scaleAnimExitSpec ?: scaleAnimExitSpec,
            )
        }
        launch {
            detail.space.animateTo(
                0f,
                animationSpec = detail.pie.spaceDegreeAnimExitSpec ?: spaceDegreeAnimExitSpec,
            )
        }
    }
}

private fun DrawScope.drawPieChart(
    data: List<Pie>,
    details: List<PieDetails>,
    pieces: MutableList<PiePiece>,
    pathMeasure: PathMeasure,
    style: Pie.Style,
    spaceDegree: Float,
    colorPrimary: Color,
    colorBackground: Color,
    separatorWidth: Float,
    labelTextSize: Float,
) {
    val maxRadius =
        when (style) {
            is Pie.Style.Fill -> minOf(size.width, size.height) / 2
            is Pie.Style.Stroke -> minOf(size.width, size.height) / 2 - style.width.toPx() / 2
        }
    // Keep the largest animated slice inside the chart bounds.
    val maxScale = details.maxOfOrNull { it.scale.value } ?: 1f
    val radius = maxRadius / maxScale.coerceAtLeast(1f)
    val total = details.sumOf { it.pie.data }
    pieces.clear()
    details.forEachIndexed { index, detail ->
        val beforeItems = data.filterIndexed { filterIndex, _ -> filterIndex < index }
        val startFromDegree = beforeItems.sumOf { it.data * DEGREES_IN_CIRCLE / total }
        val degree =
            if (index == details.size - 1) {
                DEGREES_IN_CIRCLE - startFromDegree
            } else {
                detail.pie.data * DEGREES_IN_CIRCLE / total
            }

        val pieStyle = detail.pie.style ?: style
        val drawStyle = pieDrawStyle(pieStyle)
        drawPiePiece(
            detail = detail,
            radius = radius,
            startFromDegree = startFromDegree,
            degree = degree,
            spaceDegree = spaceDegree,
            pieStyle = pieStyle,
            drawStyle = drawStyle,
            pieces = pieces,
            pathMeasure = pathMeasure,
        )

        if (index > 0 && degree < DEGREES_IN_CIRCLE) {
            val currentRadius = radius * detail.scale.value
            drawSeparatorLine(startFromDegree, currentRadius, drawStyle, center, colorBackground, separatorWidth)
        }

        if (degree >= DEGREES_IN_CIRCLE * MIN_PERCENT_TO_SHOW_LABEL) {
            drawPieLabel(
                detail = detail,
                radius = radius,
                startFromDegree = startFromDegree,
                degree = degree,
                drawStyle = drawStyle,
                pieceCount = details.size,
                colorPrimary = colorPrimary,
                labelTextSize = labelTextSize,
            )
        }
    }

    drawClosingSeparator(details, radius, total, style, colorBackground, separatorWidth)
}

private fun DrawScope.pieDrawStyle(pieStyle: Pie.Style): DrawStyle =
    if (pieStyle is Pie.Style.Stroke) {
        Stroke(width = pieStyle.width.toPx())
    } else {
        Fill
    }

private fun DrawScope.drawPiePiece(
    detail: PieDetails,
    radius: Float,
    startFromDegree: Double,
    degree: Double,
    spaceDegree: Float,
    pieStyle: Pie.Style,
    drawStyle: DrawStyle,
    pieces: MutableList<PiePiece>,
    pathMeasure: PathMeasure,
) {
    if (degree >= DEGREES_IN_CIRCLE) {
        pieces.add(
            PiePiece(
                id = detail.id,
                radius = radius * detail.scale.value,
                startFromDegree = 0f,
                endToDegree = DEGREES_IN_CIRCLE,
            ),
        )
        drawCircle(
            color = detail.color.value,
            radius = radius * detail.scale.value,
            center = center,
            style = drawStyle,
        )
    } else {
        val arcRect =
            Rect(
                center = center,
                radius = radius * detail.scale.value,
            )

        val arcStart = startFromDegree.toFloat() + detail.space.value
        val arcSweep = degree.toFloat() - (detail.space.value * 2 + spaceDegree)

        val piecePath =
            Path().apply {
                arcTo(arcRect, arcStart, arcSweep, true)
            }

        if (pieStyle is Pie.Style.Fill) {
            pathMeasure.setPath(piecePath, false)
            piecePath.reset()
            val start = pathMeasure.getPosition(0f)
            if (!start.isUnspecified) {
                piecePath.moveTo(start.x, start.y)
            }
            piecePath.lineTo(
                size.width / 2,
                size.height / 2,
            )
            piecePath.arcTo(arcRect, arcStart, arcSweep, true)
            piecePath.lineTo(
                size.width / 2,
                size.height / 2,
            )
        }

        pieces.add(
            PiePiece(
                id = detail.id,
                radius = radius * detail.scale.value,
                startFromDegree = arcStart,
                endToDegree =
                    if (arcStart + arcSweep >= DEGREES_IN_CIRCLE) {
                        DEGREES_IN_CIRCLE
                    } else {
                        arcStart + arcSweep
                    },
            ),
        )
        drawPath(
            path = piecePath,
            color = detail.color.value,
            style = drawStyle,
        )
    }
}

private fun DrawScope.drawPieLabel(
    detail: PieDetails,
    radius: Float,
    startFromDegree: Double,
    degree: Double,
    drawStyle: DrawStyle,
    pieceCount: Int,
    colorPrimary: Color,
    labelTextSize: Float,
) {
    val middleAngle = startFromDegree + degree / 2

    val labelRadius =
        if (drawStyle is Stroke) {
            val strokeWidth = drawStyle.width
            val innerRadius = radius - strokeWidth / 2
            innerRadius * INNER_RADIUS
        } else {
            radius * LABEL_RADIUS_PART
        }

    var x = center.x
    var y = center.y
    if (pieceCount > 1 || drawStyle is Stroke) {
        x = center.x + labelRadius * kotlin.math.cos(Math.toRadians(middleAngle)).toFloat()
        y = center.y + labelRadius * kotlin.math.sin(Math.toRadians(middleAngle)).toFloat()
    }
    drawIntoCanvas { canvas ->
        val textPaint =
            android.graphics.Paint().apply {
                color = colorPrimary.toArgb()
                textSize = labelTextSize
                textAlign = android.graphics.Paint.Align.CENTER
            }
        textPaint.setShadowLayer(2f, 1f, 1f, Color.Black.toArgb())
        canvas.nativeCanvas.drawText(
            detail.pie.label ?: "${detail.pie.data}",
            x,
            y,
            textPaint,
        )
    }
}

private fun DrawScope.drawClosingSeparator(
    details: List<PieDetails>,
    radius: Float,
    total: Double,
    style: Pie.Style,
    colorBackground: Color,
    separatorWidth: Float,
) {
    if (details.size > 1) {
        val firstDetail = details.first()
        val lastDetail = details.last()
        val firstDegree = firstDetail.pie.data * DEGREES_IN_CIRCLE / total

        if (firstDegree < DEGREES_IN_CIRCLE) {
            val firstRadius = radius * firstDetail.scale.value
            val lastRadius = radius * lastDetail.scale.value
            val avgRadius = (firstRadius + lastRadius) / 2f

            val lastPieStyle = lastDetail.pie.style ?: style
            val lastDrawStyle = pieDrawStyle(lastPieStyle)

            drawSeparatorLine(0.0, avgRadius, lastDrawStyle, center, colorBackground, separatorWidth)
        }
    }
}

private data class PieDetails(
    val id: String = Random.nextInt(0, ID_RANGE).toString(),
    val pie: Pie,
    val color: Animatable<Color, AnimationVector4D>,
    val scale: Animatable<Float, AnimationVector1D> = Animatable(1f),
    val space: Animatable<Float, AnimationVector1D> = Animatable(0f),
)

private data class PiePiece(
    val id: String,
    val radius: Float,
    val startFromDegree: Float,
    val endToDegree: Float,
)

@Preview(showBackground = true)
@Composable
fun PieChartPreview() {
    MoneyManagerTheme {
        Column {
            val data by remember { mutableStateOf(pieData) }
            PieChart(
                modifier = Modifier.fillMaxSize(),
                centerLabel = "23.04.2024 - 23.05.2024",
                data = data,
                style =
                    Pie.Style.Stroke(
                        dimensionResource(com.d9tilov.android.designsystem.R.dimen.pie_preview_stroke_width),
                    ),
            )
        }
    }
}

private val pieData =
    listOf(
        Pie(
            label = "Android",
            data = 20.0,
            color = android.R.color.holo_red_dark,
        ),
        Pie(
            label = "IOS",
            data = 14.0,
            color = android.R.color.holo_orange_dark,
        ),
        Pie(
            label = "MacOS",
            data = 40.0,
            color = android.R.color.holo_purple,
        ),
        Pie(
            label = "Ubuntu",
            data = 10.0,
            color = android.R.color.holo_blue_bright,
        ),
        Pie(
            label = "Manjaro",
            data = 9.0,
            color = android.R.color.holo_green_light,
        ),
        Pie(
            label = "Abc",
            data = 1.0,
            color = android.R.color.holo_blue_light,
        ),
    )

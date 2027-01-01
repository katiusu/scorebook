package io.github.scorebook

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.abs
import kotlin.math.sin

/** One plotted point. [value] == null means "no rank" (gray dot, not connected). */
data class ChartPoint(val date: String, val name: String, val value: Double?)

private data class SChartDot(val pos: Offset, val isNull: Boolean)

private val SMedianColor = Color(0xFF00C8D7)
private val SMeanColor = Color(0xFFFF2D95)
private val STargetColor = Color(0xFFFF8A00)

private data class SChartTarget(
    val samples: List<Offset>,
    val dots: List<SChartDot>,
    val topVal: Float,
    val bottomVal: Float,
    val n: Int,
    val lineCount: Int,
    val hasValues: Boolean,
    val firstLabel: String,
    val midLabel: String,
    val lastLabel: String,
    val medianVal: Double?,
    val meanVal: Double?,
    val targetVal: Double?
)

private fun sSampleCurve(pts: List<Offset>, count: Int): List<Offset> {
    if (pts.isEmpty()) return emptyList()
    if (pts.size == 1) return List(count) { pts[0] }
    val segs = pts.size - 1
    val out = ArrayList<Offset>(count)
    for (k in 0 until count) {
        val u = k * segs / (count - 1).toFloat()
        val i = u.toInt().coerceAtMost(segs - 1)
        val t = (u - i).coerceIn(0f, 1f)
        val p0 = pts[i]
        val p1 = pts[i + 1]
        val midX = (p0.x + p1.x) / 2f
        val u1 = 1f - t
        val x = u1 * u1 * u1 * p0.x + 3f * u1 * u1 * t * midX + 3f * u1 * t * t * midX + t * t * t * p1.x
        val y = u1 * u1 * u1 * p0.y + 3f * u1 * u1 * t * p0.y + 3f * u1 * t * t * p1.y + t * t * t * p1.y
        out.add(Offset(x, y))
    }
    return out
}

private fun sBuildChartTarget(points: List<ChartPoint>, invert: Boolean, targetScore: Double?): SChartTarget {
    val n = points.size
    val values = points.mapNotNull { it.value }
    val hasValues = values.isNotEmpty()
    val sorted = values.sorted()
    val medianVal: Double? = if (sorted.isEmpty()) null else {
        val m = sorted.size / 2
        if (sorted.size % 2 == 1) sorted[m] else (sorted[m - 1] + sorted[m]) / 2.0
    }
    val meanVal: Double? = if (values.isEmpty()) null else values.average()
    val rangeValues = if (targetScore != null) values + targetScore else values
    val minV = rangeValues.minOrNull() ?: 0.0
    val maxV = rangeValues.maxOrNull() ?: 1.0
    val range = (maxV - minV).let { if (it < 1e-6) 1.0 else it }
    val margin = range * 0.15
    // Screen y = 0 (top) maps to topVal, screen y = 1 (bottom) maps to bottomVal.
    // invert flips the y axis only (best rank on top); the values themselves are untouched.
    val topD = if (invert) minV - margin else maxV + margin
    val bottomD = if (invert) maxV + margin else minV - margin
    val denom = (bottomD - topD).let { if (abs(it) < 1e-6) 1.0 else it }
    val dots = points.mapIndexed { i, p ->
        val x = if (n <= 1) 0.5f else i / (n - 1).toFloat()
        val v = p.value
        val y = if (v == null) 0.9f else ((v - topD) / denom).toFloat()
        SChartDot(Offset(x, y), v == null)
    }
    val linePts = dots.filter { !it.isNull }.map { it.pos }
    val samples = sSampleCurve(linePts, 56)
    val first = points.firstOrNull()?.date?.takeLast(5) ?: ""
    val last = points.lastOrNull()?.date?.takeLast(5) ?: ""
    val mid = if (n > 2) points[n / 2].date.takeLast(5) else ""
    return SChartTarget(
        samples = samples,
        dots = dots,
        topVal = topD.toFloat(),
        bottomVal = bottomD.toFloat(),
        n = n,
        lineCount = linePts.size,
        hasValues = hasValues,
        firstLabel = first,
        midLabel = mid,
        lastLabel = last,
        medianVal = medianVal,
        meanVal = meanVal,
        targetVal = targetScore
    )
}

private fun sLerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t
private fun sLerpD(a: Double, b: Double, t: Float): Double = a + (b - a) * t
private fun sLerpOffset(a: Offset, b: Offset, t: Float): Offset = Offset(sLerpF(a.x, b.x, t), sLerpF(a.y, b.y, t))

private fun DrawScope.sDrawRefLine(
    left: Float,
    right: Float,
    top: Float,
    ph: Float,
    topVal: Float,
    bottomVal: Float,
    value: Double,
    color: Color,
    alpha: Float,
    stroke: Float,
    dash: PathEffect
) {
    if (alpha <= 0.01f || ph <= 0f || right <= left) return
    val denom = bottomVal - topVal
    if (abs(denom) < 1e-6f) return
    val frac = ((value.toFloat() - topVal) / denom).coerceIn(0f, 1f)
    val y = top + ph * frac
    drawLine(color.copy(alpha = alpha), Offset(left, y), Offset(right, y), strokeWidth = stroke, pathEffect = dash)
}

@Composable
private fun SChartCanvas(
    target: SChartTarget,
    color: Color,
    invert: Boolean,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val nullColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val medianColor = SMedianColor
    val meanColor = SMeanColor
    var cur by remember { mutableStateOf<SChartTarget?>(null) }
    var prev by remember { mutableStateOf<SChartTarget?>(null) }
    val t = remember { Animatable(1f) }
    LaunchedEffect(target) {
        val c = cur
        if (c == null) {
            cur = target
            prev = null
            t.snapTo(0f)
            t.animateTo(1f, tween(860, easing = FastOutSlowInEasing))
        } else if (c != target) {
            prev = c
            cur = target
            t.snapTo(0f)
            t.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        }
    }
    val selScale by animateFloatAsState(
        targetValue = if (selected != null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "chartSelScale"
    )
    var lastSel by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(selected) { if (selected != null) lastSel = selected }
    val pulse = rememberInfiniteTransition(label = "chartPulse")
    val pulseValue by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "chartPulseValue"
    )
    val curSelected = rememberUpdatedState(selected)
    val curOnSelect = rememberUpdatedState(onSelect)
    Canvas(
        modifier = modifier.pointerInput(target) {
            detectTapGestures { tap ->
                val left = 44.dp.toPx()
                val right = 32.dp.toPx()
                val pw = size.width - left - right
                if (pw <= 0f) return@detectTapGestures
                val n = target.n
                if (n <= 0) return@detectTapGestures
                val idx = if (n <= 1) 0 else Math.round((tap.x - left) / pw * (n - 1)).coerceIn(0, n - 1)
                val dotX = left + (if (n <= 1) 0.5f else idx / (n - 1).toFloat()) * pw
                if (abs(tap.x - dotX) <= 30.dp.toPx()) {
                    curOnSelect.value(if (curSelected.value == idx) null else idx)
                }
            }
        }
    ) {
        val left = 44.dp.toPx()
        val right = 32.dp.toPx()
        val top = 30.dp.toPx()
        val bottom = 28.dp.toPx()
        val pw = size.width - left - right
        val ph = size.height - top - bottom
        if (pw <= 0f || ph <= 0f) return@Canvas
        val c = cur ?: return@Canvas
        val p = prev
        val prog = t.value
        val morph = p != null
        val topVal = if (p != null) sLerpF(p.topVal, c.topVal, prog) else c.topVal
        val bottomVal = if (p != null) sLerpF(p.bottomVal, c.bottomVal, prog) else c.bottomVal
        val textAlpha = ((if (morph) 1f else prog) * 255).toInt().coerceIn(0, 255)
        val textPaint = android.graphics.Paint().apply {
            this.color = labelColor.toArgb()
            textSize = 11.sp.toPx()
            isAntiAlias = true
            alpha = textAlpha
        }
        for (i in 0..3) {
            val y = top + ph * i / 3f
            drawLine(gridColor, Offset(left, y), Offset(left + pw, y), strokeWidth = 1.dp.toPx())
        }
        if (c.hasValues) {
            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                val axisPaint = android.graphics.Paint(textPaint).apply { alpha = textAlpha }
                for (i in 0..3) {
                    val y = top + ph * i / 3f
                    val v = topVal + (bottomVal - topVal) * i / 3f
                    nc.drawText(
                        if (invert) Math.round(v).toString() else fmtNum(Math.round(v * 10) / 10.0),
                        4.dp.toPx(), y + 4.dp.toPx(), axisPaint
                    )
                }
            }
        }
        // Reference dashed lines: median, mean, and (score charts only) target.
        val lineReveal = if (morph) 1f else prog
        val dash = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 6.dp.toPx()), 0f)
        val refStroke = 2.2.dp.toPx()
        c.medianVal?.let { cv ->
            val mv = p?.medianVal?.let { pv -> sLerpD(pv, cv, prog) } ?: cv
            sDrawRefLine(left, left + pw, top, ph, topVal, bottomVal, mv, medianColor, lineReveal, refStroke, dash)
        }
        c.meanVal?.let { cv ->
            val mv = p?.meanVal?.let { pv -> sLerpD(pv, cv, prog) } ?: cv
            sDrawRefLine(left, left + pw, top, ph, topVal, bottomVal, mv, meanColor, lineReveal, refStroke, dash)
        }
        if (p != null) {
            val ct = c.targetVal
            val pt = p.targetVal
            when {
                ct != null && pt != null -> sDrawRefLine(left, left + pw, top, ph, topVal, bottomVal, sLerpD(pt, ct, prog), STargetColor, 1f, refStroke, dash)
                ct != null -> sDrawRefLine(left, left + pw, top, ph, topVal, bottomVal, ct, STargetColor, prog, refStroke, dash)
                pt != null -> sDrawRefLine(left, left + pw, top, ph, topVal, bottomVal, pt, STargetColor, 1f - prog, refStroke, dash)
            }
        } else {
            c.targetVal?.let { sDrawRefLine(left, left + pw, top, ph, topVal, bottomVal, it, STargetColor, prog, refStroke, dash) }
        }
        val samples = if (p != null && p.samples.size == c.samples.size) {
            List(c.samples.size) { i -> sLerpOffset(p.samples[i], c.samples[i], prog) }
        } else c.samples
        val screen = samples.map { Offset(left + it.x * pw, top + it.y * ph) }
        val dotPos = if (p != null && p.dots.size == c.dots.size) {
            List(c.dots.size) { i ->
                val cd = c.dots[i]
                val pd = p.dots[i]
                if (cd.isNull == pd.isNull) sLerpOffset(pd.pos, cd.pos, prog) else cd.pos
            }
        } else c.dots.map { it.pos }
        val dotScreens = dotPos.map { Offset(left + it.x * pw, top + it.y * ph) }
        val activeSel = curSelected.value?.takeIf { it in c.dots.indices }
        val sel = activeSel ?: lastSel?.takeIf { it in c.dots.indices }
        val render: DrawScope.() -> Unit = {
            if (c.lineCount >= 2) {
                val linePath = Path().apply {
                    moveTo(screen[0].x, screen[0].y)
                    for (i in 1 until screen.size) lineTo(screen[i].x, screen[i].y)
                }
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(screen.last().x, top + ph)
                    lineTo(screen.first().x, top + ph)
                    close()
                }
                drawPath(areaPath, brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent), startY = top, endY = top + ph))
                drawPath(linePath, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        // Draw every dot on the topmost layer, above lines, axes and labels.
        val drawDots: DrawScope.() -> Unit = {
            val px = 3.dp.toPx() / 3f
            c.dots.forEachIndexed { i, d ->
                val n = c.dots.size
                val delay = if (n > 1) i / (n - 1).toFloat() * 0.35f else 0f
                val rp = ((prog - delay) / 0.65f).coerceIn(0f, 1f)
                val bounce = if (morph) 1f + 0.25f * sin(prog * (Math.PI.toFloat())) * prog * prog
                else rp * rp * (3f - 2f * rp) * (1f + 0.38f * sin(rp * (Math.PI.toFloat())))
                val alpha = if (morph) 1f else rp
                if (alpha > 0.001f && bounce > 0.001f) {
                    val base = if (d.isNull) nullColor else color
                    val grow = if (sel == i && selScale > 0.001f) 1f + 0.22f * selScale else 1f
                    drawCircle(Color.White, radius = 5.dp.toPx() * bounce * grow, center = dotScreens[i], alpha = alpha)
                    drawCircle(base, radius = (if (d.isNull) 3f else 3.5f) * bounce * grow * px, center = dotScreens[i], alpha = alpha)
                }
            }
            if (sel != null && selScale > 0.01f) {
                val center = dotScreens[sel]
                val selColor = if (c.dots[sel].isNull) nullColor else color
                val active = activeSel != null
                if (active) {
                    val p1 = pulseValue
                    val p2 = (pulseValue + 0.5f) % 1f
                    drawCircle(selColor.copy(alpha = 0.20f * (1f - p1) * selScale), radius = (13f + 11f * p1).dp.toPx() * selScale, center = center)
                    drawCircle(selColor.copy(alpha = 0.14f * (1f - p2) * selScale), radius = (13f + 11f * p2).dp.toPx() * selScale, center = center)
                }
                drawCircle(selColor.copy(alpha = 0.20f * selScale), radius = 13.dp.toPx() * selScale, center = center)
                drawCircle(Color.White, radius = 6.5.dp.toPx() * selScale, center = center, alpha = selScale.coerceIn(0f, 1f))
                drawCircle(selColor, radius = 4.5.dp.toPx() * selScale, center = center, alpha = selScale.coerceIn(0f, 1f))
            }
        }
        if (!morph) {
            clipRect(left = left - 8.dp.toPx(), top = 0f, right = left + pw * prog + 8.dp.toPx(), bottom = size.height) { render() }
        } else {
            render()
        }
        if (c.n >= 1) {
            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                val pLeft = android.graphics.Paint(textPaint).apply { textAlign = android.graphics.Paint.Align.LEFT }
                nc.drawText(c.firstLabel, left, size.height - 6.dp.toPx(), pLeft)
                val pRight = android.graphics.Paint(textPaint).apply { textAlign = android.graphics.Paint.Align.RIGHT }
                nc.drawText(c.lastLabel, left + pw, size.height - 6.dp.toPx(), pRight)
                if (c.n > 2) {
                    val pMid = android.graphics.Paint(textPaint).apply { textAlign = android.graphics.Paint.Align.CENTER }
                    nc.drawText(c.midLabel, left + pw / 2f, size.height - 6.dp.toPx(), pMid)
                }
            }
        }
        if (!morph) {
            val m = 36.dp.toPx()
            clipRect(left = left - m, top = 0f, right = left + pw * prog + m, bottom = size.height) { drawDots() }
        } else {
            drawDots()
        }
    }
}

@Composable
private fun SChartInfo(repo: Repo, point: ChartPoint?, unit: String) {
    AnimatedContent(
        targetState = point,
        transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(initialScale = 0.92f, animationSpec = tween(240))) togetherWith fadeOut(tween(120))
        },
        label = "chartInfo",
        modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp)
    ) { pt ->
        if (pt == null) {
            Text(
                repo.t("点按数据点查看详情", "Tap a data point for details"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            val v = pt.value
            Text(
                pt.date + " · " + pt.name + " · " + (if (v == null) repo.t("无排名", "No rank") else fmtNum(v) + unit),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (v == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SChartSummary(repo: Repo, median: Double?, mean: Double?, unit: String) {
    AnimatedContent(
        targetState = median to mean,
        transitionSpec = {
            (fadeIn(tween(260)) + slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 8 }) togetherWith fadeOut(tween(120))
        },
        label = "chartSummary"
    ) { st ->
        Column {
            Text(
                repo.t("中位数 ", "Median ") + (st.first?.let { fmtNum(it) + unit } ?: "—"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                repo.t("平均数 ", "Mean ") + (st.second?.let { fmtNum(it) + unit } ?: "—"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChartCard(
    repo: Repo,
    title: String,
    points: List<ChartPoint>,
    color: Color,
    invert: Boolean,
    unit: String,
    modifier: Modifier = Modifier,
    targetScore: Double? = null
) {
    val medianColor = SMedianColor
    val meanColor = SMeanColor
    val target = remember(points, invert, targetScore) { sBuildChartTarget(points, invert, targetScore) }
    val nums = remember(points) { points.mapNotNull { it.value } }
    val median: Double? = remember(nums) {
        if (nums.isEmpty()) null else {
            val s = nums.sorted()
            val m = s.size / 2
            if (s.size % 2 == 1) s[m] else (s[m - 1] + s[m]) / 2.0
        }
    }
    val mean: Double? = remember(nums) { if (nums.isEmpty()) null else nums.average() }
    var selected by remember(points, invert) { mutableStateOf<Int?>(null) }
    var open by remember { mutableStateOf(false) }
    LaunchedEffect(points.isEmpty()) { if (points.isEmpty()) open = false }

    SBCard(modifier) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (points.isEmpty()) {
            Text(
                repo.t("暂无数据", "No data yet"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = 44.dp),
                textAlign = TextAlign.Center
            )
        } else {
            Spacer(Modifier.height(4.dp))
            SChartCanvas(
                target = target,
                color = color,
                invert = invert,
                selected = selected,
                onSelect = { selected = it },
                modifier = Modifier.fillMaxWidth().height(240.dp)
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (median != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.width(18.dp).height(4.dp)) {
                            drawLine(
                                medianColor,
                                Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(repo.t("中位数", "Median"), style = MaterialTheme.typography.labelSmall, color = medianColor, maxLines = 1)
                    }
                }
                if (mean != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.width(18.dp).height(4.dp)) {
                            drawLine(
                                meanColor,
                                Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(repo.t("平均数", "Mean"), style = MaterialTheme.typography.labelSmall, color = meanColor, maxLines = 1)
                    }
                }
                if (targetScore != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.width(18.dp).height(4.dp)) {
                            drawLine(
                                STargetColor,
                                Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f),
                                strokeWidth = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(repo.t("目标 ", "Target ") + fmtNum(targetScore), style = MaterialTheme.typography.labelSmall, color = STargetColor, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            SChartInfo(repo, selected?.let { points.getOrNull(it) }, unit)
            Spacer(Modifier.height(2.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    SChartSummary(repo, median, mean, unit)
                }
                IconButton(onClick = { open = true }) {
                    Icon(
                        Icons.Rounded.ZoomOutMap,
                        contentDescription = repo.t("放大查看", "Enlarge chart"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (open && points.isNotEmpty()) {
        Dialog(
            onDismissRequest = { open = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var dSelected by remember { mutableStateOf<Int?>(null) }
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { open = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = repo.t("关闭", "Close"))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    SChartInfo(repo, dSelected?.let { points.getOrNull(it) }, unit)
                    Spacer(Modifier.height(4.dp))
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val hs = rememberScrollState()
                        LaunchedEffect(hs.maxValue, points.size) {
                            if (hs.maxValue > 0) hs.scrollTo(hs.maxValue)
                        }
                        val chartWidth = maxOf(maxWidth, (points.size * 76).dp)
                        Box(Modifier.horizontalScroll(hs)) {
                            SChartCanvas(
                                target = target,
                                color = color,
                                invert = invert,
                                selected = dSelected,
                                onSelect = { dSelected = it },
                                modifier = Modifier.width(chartWidth).height(300.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (median != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(Modifier.width(18.dp).height(4.dp)) {
                                    drawLine(
                                        medianColor,
                                        Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f),
                                        strokeWidth = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(repo.t("中位数", "Median"), style = MaterialTheme.typography.labelSmall, color = medianColor, maxLines = 1)
                            }
                        }
                        if (mean != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(Modifier.width(18.dp).height(4.dp)) {
                                    drawLine(
                                        meanColor,
                                        Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f),
                                        strokeWidth = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(repo.t("平均数", "Mean"), style = MaterialTheme.typography.labelSmall, color = meanColor, maxLines = 1)
                            }
                        }
                        if (targetScore != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(Modifier.width(18.dp).height(4.dp)) {
                                    drawLine(
                                        STargetColor,
                                        Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f),
                                        strokeWidth = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(repo.t("目标 ", "Target ") + fmtNum(targetScore), style = MaterialTheme.typography.labelSmall, color = STargetColor, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SChartSummary(repo, median, mean, unit)
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

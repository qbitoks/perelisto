package app.perelisto.feature.reader

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.toArgb
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure curl fold geometry for a [width]×[height] page at turn progress [turned] (`0` flat … `1` gone).
 * Kept Android-free so invariants (zero dead zone, clean exit, bounded tilt) are covered by JVM tests.
 */
internal data class CurlGeometry(
    val foldPos: Float,
    val anchorY: Float,
    val dirX: Float,
    val dirY: Float,
    val radius: Float,
    val shadowReach: Float,
) {
    /** Signed distance from the fold axis along `(dirX, dirY)`: `<= 0` flat front, `[0, radius]` curved ridge. */
    fun distance(x: Float, y: Float): Float = x * dirX + (y - anchorY) * dirY - foldPos
}

internal fun curlGeometry(turned: Float, width: Float, height: Float, anchorY: Float): CurlGeometry {
    val w = width.coerceAtLeast(1f)
    val h = height.coerceAtLeast(1f)
    val t = turned.coerceIn(0f, 1f)
    val ay = anchorY.coerceIn(0f, h)

    // Dynamic bend radius: starts tight so early peels lift cleanly, opens mid-turn, tightens near the spine.
    val base = min(w, h * 1.25f)
    val radius = base * (0.042f + 0.028f * sin(PI.toFloat() * t))
    val shadowReach = radius * 1.25f

    // Aspect-bounded lift angle that straightens smoothly as the sheet settles into the vertical left spine.
    val maxShift = min(0.14f * w, 0.14f * h)
    val yNorm = (ay / h) - 0.5f
    val straighten = 1f - 0.55f * t * t
    val sinA = ((maxShift / h) * (2f * yNorm) * straighten).coerceIn(-0.22f, 0.22f)
    val cosA = sqrt((1f - sinA * sinA).coerceAtLeast(0f))

    // Exact projections of the page rectangle onto dir relative to (0, ay).
    val pMax = w * cosA + max(-ay * sinA, (h - ay) * sinA)
    val pMin = min(-ay * sinA, (h - ay) * sinA)

    // t = 0 sits right at the rightmost corner (zero dead zone); t = 1 clears the leftmost corner plus shadow.
    val start = pMax
    val end = pMin - (radius + shadowReach)
    val foldPos = start + (end - start) * t

    return CurlGeometry(
        foldPos = foldPos,
        anchorY = ay,
        dirX = cosA,
        dirY = sinA,
        radius = radius,
        shadowReach = shadowReach,
    )
}

/**
 * «Загиб» (Apple Books–style page curl): wraps the page smoothly over a dynamic cylinder with
 * C¹-continuous lighting across the fold, soft diffused ink bleed-through on the back, subpixel
 * anti-aliased sheet edges, lifted-flap & crease shadows, and theme-aware shading (including OLED black).
 *
 * The shader deforms the page layer's own picture (`content`), so nothing is rendered to bitmaps.
 */
@RequiresApi(33)
internal class PageCurl {
    private val shader = RuntimeShader(SHADER)

    /**
     * Effect for a page turned by [turned] (`0` flat … `1` gone) of a [width]×[height] layer.
     * [anchorY] is the finger's vertical position; it tilts the fold organically like a lifted corner.
     */
    fun effect(turned: Float, width: Float, height: Float, anchorY: Float, paper: Color): androidx.compose.ui.graphics.RenderEffect {
        val g = curlGeometry(turned, width, height, anchorY)
        shader.setFloatUniform("size", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        shader.setFloatUniform("fold", g.foldPos, g.anchorY)
        shader.setFloatUniform("dir", g.dirX, g.dirY)
        shader.setFloatUniform("radius", g.radius)
        shader.setFloatUniform("shadowReach", g.shadowReach)
        shader.setColorUniform("paper", paper.copy(alpha = 1f).toArgb())
        return RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }

    companion object {
        /** The deformation needs AGSL; older systems fall back to «Скольжение». */
        val supported: Boolean get() = Build.VERSION.SDK_INT >= 33

        private const val SHADER = """
uniform shader content;
uniform float2 size;
uniform float2 fold;
uniform float2 dir;
uniform float radius;
uniform float shadowReach;
layout(color) uniform half4 paper;

const float PI = 3.14159265;

// Signed distance to the page rectangle [0, size.x] x [0, size.y] (< 0 inside, > 0 outside).
float pageSdf(float2 p) {
    float2 q = abs(p - size * 0.5) - size * 0.5;
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0);
}

float3 samplePage(float2 p) {
    float2 clamped = clamp(p, float2(0.5), size - float2(0.5));
    return float4(content.eval(clamped)).rgb;
}

half4 main(float2 xy) {
    float proj = xy.x * dir.x + (xy.y - fold.y) * dir.y;
    float d = proj - fold.x;

    float3 paperRgb = float3(paper.rgb);
    float paperLum = dot(paperRgb, float3(0.2126, 0.7152, 0.0722));
    float darkFactor = 1.0 - smoothstep(0.18, 0.45, paperLum);
    float paperWarmth = clamp((paperRgb.r - paperRgb.b) * 3.0, 0.0, 1.0) * (1.0 - darkFactor);

    float frontMask = 0.0;
    float backMask = 0.0;
    float sdFront = 1e6;
    float sdBack = 1e6;
    float3 frontRgb = float3(0.0);
    float3 backRgb = float3(0.0);

    if (d <= radius + 1.0) {
        float cylMask = 1.0 - smoothstep(radius - 0.85, radius + 0.85, d);
        float dc = clamp(d, -1e6, radius);
        float arc = dc >= 0.0 ? radius * asin(clamp(dc / radius, -1.0, 1.0)) : 0.0;

        // Back of the sheet (C1 continuous across d = 0): flat turned flap + upper half of cylinder.
        float sBack = dc >= 0.0 ? PI * radius - arc : PI * radius - dc;
        float2 srcBack = xy + (sBack - d) * dir;
        sdBack = pageSdf(srcBack);
        backMask = (1.0 - smoothstep(-0.65, 0.70, sdBack)) * cylMask;

        // Front of the sheet (C1 continuous across d = 0): flat front + lower half of cylinder.
        float sFront = dc >= 0.0 ? arc : dc;
        float2 srcFront = xy + (sFront - d) * dir;
        sdFront = pageSdf(srcFront);
        frontMask = (1.0 - smoothstep(0.0, 1.35, sdFront)) * cylMask;

        if (frontMask > 0.001 && backMask < 0.999) {
            float3 c = samplePage(srcFront);
            float f = clamp(d / radius, 0.0, 1.0);
            float curveShade = 1.0 - mix(0.20, 0.34, darkFactor) * f * f;

            // Airy shadow cast by the hovering back flap onto both the flat front and lower cylinder.
            float flapW = radius * (0.45 + 0.45 * (1.0 - f));
            float su = clamp(max(0.0, sdBack) / flapW, 0.0, 1.0);
            float flapSh = (1.0 - su) * (1.0 - su) * (1.0 - su) * mix(0.15, 0.36, darkFactor);
            float cu = clamp(max(0.0, sdBack) / (radius * 0.16), 0.0, 1.0);
            float contactSh = (1.0 - cu) * (1.0 - cu) * mix(0.045, 0.12, darkFactor);

            float shade = max(0.0001, curveShade * (1.0 - flapSh - contactSh));
            float3 tint = float3(
                shade,
                pow(shade, 1.0 + 0.05 * paperWarmth),
                pow(shade, 1.0 + 0.12 * paperWarmth)
            );
            frontRgb = c * tint;
        }

        if (backMask > 0.001) {
            // 4-tap softened bleed-through scaled to screen DPI so mirrored ink feels fibrous, not stamped.
            float o = clamp(radius * 0.036, 1.0, 3.0);
            float3 c = (
                samplePage(srcBack + float2(-o, -o)) +
                samplePage(srcBack + float2( o, -o)) +
                samplePage(srcBack + float2(-o,  o)) +
                samplePage(srcBack + float2( o,  o))
            ) * 0.25;

            float bleed = mix(0.88, 0.89, darkFactor);
            float3 base = mix(c, paperRgb, bleed);

            // Subtle back-sheet tonal lift: lets ridge highlights read on pure white and pure OLED black.
            float brightLift = smoothstep(0.82, 0.98, paperLum);
            float backTone = 1.0 - 0.022 * brightLift;
            float darkMix = smoothstep(0.0, 0.12, paperLum);
            float3 darkLift = mix(float3(0.068, 0.068, 0.074), paperRgb * 0.36 + float3(0.036), darkMix);
            base = base * backTone + darkFactor * darkLift;

            // Cosine cylindrical shading (C1 at d = 0) + subtle grazing bounce light.
            float f = clamp(d / radius, 0.0, 1.0);
            float cosT = sqrt(max(0.0, 1.0 - f * f));
            float cylDiffuse = mix(mix(0.77, 0.44, darkFactor), 1.0, pow(max(cosT, 0.0001), 0.72));
            float bounce = (1.0 - darkFactor) * 0.035 * f * f * f;
            float3 shade = float3(
                cylDiffuse + bounce,
                pow(max(cylDiffuse, 0.0001), 1.0 + 0.05 * paperWarmth) + bounce,
                pow(max(cylDiffuse, 0.0001), 1.0 + 0.13 * paperWarmth) + bounce
            );

            // Soft satin ridge highlight (C-infinity across d = 0).
            float rd = (d / radius) - 0.14;
            float spec = exp(-(rd * rd) / (2.0 * 0.38 * 0.38));
            float specAmt = mix(0.048, 0.082, darkFactor) * spec;
            float3 specColor = float3(specAmt, specAmt, specAmt * (1.0 - 0.05 * paperWarmth));

            // Delicate catch-light along the loose paper edge so blank margins stay crisp.
            float rimW = clamp(radius * 0.06, 1.5, 4.0);
            float edgeRim = (1.0 - smoothstep(0.0, rimW, abs(sdBack))) * mix(0.025, 0.050, darkFactor);

            backRgb = clamp(base * shade + specColor + float3(edgeRim), float3(0.0), float3(1.0));
        }
    }

    // Layer 0: two-component shadow (tight crease + wide penumbra) cast onto the revealed page underneath.
    float dxU = max(0.0, d - radius);
    float uDist = d > radius ? dxU : max(0.0, min(sdFront, sdBack));
    if (d > radius) {
        float sEdge = PI * 0.5 * radius;
        float ey = xy.y + (sEdge - radius - dxU) * dir.y;
        float edgeOutY = max(-ey, ey - size.y);
        if (edgeOutY > 0.0) {
            uDist = length(float2(dxU, edgeOutY));
        }
    }
    float c1 = 1.0 - clamp(uDist / (radius * 0.28), 0.0, 1.0);
    float c2 = 1.0 - clamp(uDist / shadowReach, 0.0, 1.0);
    float underAlpha = clamp(
        c1 * c1 * mix(0.19, 0.36, darkFactor) +
        c2 * c2 * c2 * mix(0.10, 0.20, darkFactor),
        0.0, 0.65
    );

    // Porter-Duff premultiplied SRC_OVER: back over front over cast shadow.
    float4 outColor = float4(0.0, 0.0, 0.0, underAlpha);
    if (frontMask > 0.001) {
        outColor = float4(frontRgb * frontMask, frontMask) + outColor * (1.0 - frontMask);
    }
    if (backMask > 0.001) {
        outColor = float4(backRgb * backMask, backMask) + outColor * (1.0 - backMask);
    }
    return half4(outColor);
}
"""
    }
}

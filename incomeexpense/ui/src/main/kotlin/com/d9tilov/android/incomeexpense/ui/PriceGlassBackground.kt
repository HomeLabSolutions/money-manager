package com.d9tilov.android.incomeexpense.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.dimensionResource
import com.d9tilov.android.designsystem.component.MmNavigationDefaults
import com.d9tilov.android.designsystem.R as DesignSystemR

internal const val DARK_LUMINANCE_THRESHOLD = 0.5f

private const val PRICE_DISPERSION = 0.16f
private const val PRICE_SPECULAR_LIGHT = 0.55f
private const val PRICE_SPECULAR_DARK = 0.30f
private const val PRICE_DOME_SHEEN_LIGHT = 0.22f
private const val PRICE_DOME_SHEEN_DARK = 0.08f
private const val PRICE_AURA_MIX_LIGHT = 0.65f
private const val PRICE_AURA_MIX_DARK = 0.48f

private const val PRICE_LIQUID_GLASS_AGSL = """
    uniform float2 uSize;
    uniform float uRefraction;
    uniform float uDispersion;
    uniform float uSpecular;
    uniform float uDomeSheen;
    uniform float3 uBaseColor;
    uniform float3 uPrimaryAura;
    uniform float3 uTertiaryAura;
    uniform float3 uMeniscusShade;

    float3 sampleAura(float2 uv) {
        float2 orbA = float2(0.24, 0.32);
        float2 orbB = float2(0.76, 0.68);
        float glowA = exp(-dot(uv - orbA, uv - orbA) * 5.2);
        float glowB = exp(-dot(uv - orbB, uv - orbB) * 5.2);
        float3 col = mix(uBaseColor, uPrimaryAura, clamp(glowA * 0.72, 0.0, 1.0));
        col = mix(col, uTertiaryAura, clamp(glowB * 0.62, 0.0, 1.0));
        return col;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = uSize * 0.5;
        float radius = max(halfSize.y, 1.0);
        float2 p = fragCoord - halfSize;
        float spineHalf = max(halfSize.x - radius, 0.0);
        float2 closest = float2(clamp(p.x, -spineHalf, spineHalf), 0.0);
        float2 delta = p - closest;
        float dist = length(delta);
        float2 normal = dist > 0.001 ? (delta / dist) : float2(0.0, -1.0);

        float radial = clamp(dist / radius, 0.0, 1.0);
        float bevel = pow(smoothstep(0.20, 1.0, radial), 2.1);
        float2 refractOffset = -normal * (bevel * uRefraction);
        float2 safeSize = max(uSize, float2(1.0, 1.0));

        float rCol = sampleAura((fragCoord + refractOffset * (1.0 - uDispersion)) / safeSize).r;
        float gCol = sampleAura((fragCoord + refractOffset) / safeSize).g;
        float bCol = sampleAura((fragCoord + refractOffset * (1.0 + uDispersion)) / safeSize).b;
        float3 glassRgb = float3(rCol, gCol, bCol);

        float meniscus = smoothstep(0.72, 0.88, radial) * (1.0 - smoothstep(0.88, 1.0, radial));
        glassRgb = mix(glassRgb, uMeniscusShade, meniscus * 0.16);

        float dome = smoothstep(0.25, -0.95, p.y / radius) * (1.0 - bevel * 0.45);
        glassRgb = clamp(glassRgb + float3(dome * uDomeSheen), 0.0, 1.0);

        float2 lightDir = normalize(float2(-0.35, -0.92));
        float topCatch = max(dot(normal, lightDir), 0.0);
        float bottomCaustic = max(dot(normal, -lightDir), 0.0) * 0.48;
        float fresnel = pow(smoothstep(0.55, 1.0, radial), 3.0);
        float rimGleam = fresnel * (0.36 + 0.64 * (topCatch + bottomCaustic)) * uSpecular;

        float3 finalRgb = clamp(glassRgb + float3(rimGleam), 0.0, 1.0);
        return half4(half(finalRgb.r), half(finalRgb.g), half(finalRgb.b), half(1.0));
    }
"""

@Composable
internal fun Modifier.priceGlassBackground(): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        liquidGlassPriceBackground()
    } else {
        background(
            brush = MmNavigationDefaults.navigationGlassBrush(blurEnabled = false),
            shape = CircleShape,
        )
    }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun Modifier.liquidGlassPriceBackground(): Modifier {
    val colors = MaterialTheme.colorScheme
    val isDark = colors.surface.luminance() < DARK_LUMINANCE_THRESHOLD
    val baseSurface = if (isDark) colors.surfaceContainerHigh else colors.surfaceContainerLowest
    val auraMix = if (isDark) PRICE_AURA_MIX_DARK else PRICE_AURA_MIX_LIGHT
    val primaryAura = lerp(baseSurface, colors.primaryContainer, auraMix)
    val tertiaryAura = lerp(baseSurface, colors.tertiaryContainer, auraMix)
    val meniscusShade = colors.primary
    val specular = if (isDark) PRICE_SPECULAR_DARK else PRICE_SPECULAR_LIGHT
    val domeSheen = if (isDark) PRICE_DOME_SHEEN_DARK else PRICE_DOME_SHEEN_LIGHT
    val refractionDepth = dimensionResource(DesignSystemR.dimen.navigation_bar_liquid_refraction)
    val runtimeShader = remember { RuntimeShader(PRICE_LIQUID_GLASS_AGSL) }
    val shaderBrush = remember(runtimeShader) { ShaderBrush(runtimeShader) }

    return this.drawBehind {
        runtimeShader.setFloatUniform("uSize", size.width, size.height)
        runtimeShader.setFloatUniform("uRefraction", refractionDepth.toPx())
        runtimeShader.setFloatUniform("uDispersion", PRICE_DISPERSION)
        runtimeShader.setFloatUniform("uSpecular", specular)
        runtimeShader.setFloatUniform("uDomeSheen", domeSheen)
        runtimeShader.setFloatUniform("uBaseColor", baseSurface.red, baseSurface.green, baseSurface.blue)
        runtimeShader.setFloatUniform("uPrimaryAura", primaryAura.red, primaryAura.green, primaryAura.blue)
        runtimeShader.setFloatUniform("uTertiaryAura", tertiaryAura.red, tertiaryAura.green, tertiaryAura.blue)
        runtimeShader.setFloatUniform(
            "uMeniscusShade",
            meniscusShade.red,
            meniscusShade.green,
            meniscusShade.blue,
        )
        drawRect(brush = shaderBrush)
    }
}

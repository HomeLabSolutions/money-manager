/*
 * Copyright 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.d9tilov.android.designsystem.component

import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import android.graphics.RenderEffect as AndroidRenderEffect

private const val LIQUID_DISPERSION = 0.16f
private const val HALF_MULTIPLIER = 0.5f

private const val LIQUID_GLASS_AGSL_SHADER = """
    uniform shader content;
    uniform float2 uCenter;
    uniform float2 uHalfSize;
    uniform float uRadius;
    uniform float uRefraction;
    uniform float uDispersion;
    uniform float4 uTintColor;
    uniform float uSpecular;

    half4 main(float2 fragCoord) {
        float2 p = fragCoord - uCenter;
        float spineHalfLen = max(uHalfSize.x - uRadius, 0.0);
        float2 closestSpine = float2(clamp(p.x, -spineHalfLen, spineHalfLen), 0.0);
        float2 delta = p - closestSpine;
        float distFromSpine = length(delta);
        float2 normal = distFromSpine > 0.001 ? (delta / distFromSpine) : float2(0.0, -1.0);

        float radial = clamp(distFromSpine / max(uRadius, 1.0), 0.0, 1.0);
        float bevel = pow(smoothstep(0.24, 1.0, radial), 2.1);
        float2 refractOffset = -normal * (bevel * uRefraction);

        float rSample = float(content.eval(fragCoord + refractOffset * (1.0 - uDispersion)).r);
        float gSample = float(content.eval(fragCoord + refractOffset).g);
        float bSample = float(content.eval(fragCoord + refractOffset * (1.0 + uDispersion)).b);
        float3 glassRgb = float3(rSample, gSample, bSample);

        glassRgb = mix(glassRgb, uTintColor.rgb, uTintColor.a);

        float2 lightDir = normalize(float2(-0.32, -0.95));
        float topCatch = max(dot(normal, lightDir), 0.0);
        float bottomCaustic = max(dot(normal, -lightDir), 0.0) * 0.45;
        float fresnelRim = pow(smoothstep(0.58, 1.0, radial), 3.2);
        float rimGleam = fresnelRim * (0.35 + 0.65 * (topCatch + bottomCaustic)) * uSpecular;

        float3 finalRgb = clamp(glassRgb + float3(rimGleam), 0.0, 1.0);
        return half4(half(finalRgb.r), half(finalRgb.g), half(finalRgb.b), half(1.0));
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class LiquidGlassShader {
    private val runtimeShader = RuntimeShader(LIQUID_GLASS_AGSL_SHADER)

    fun createEffect(
        size: Size,
        overscanPx: Float,
        refractionPx: Float,
        tintColor: Color,
        specularIntensity: Float,
        blurPx: Float,
    ): RenderEffect {
        val capsuleWidth = (size.width - overscanPx * 2f).coerceAtLeast(1f)
        val capsuleHeight = (size.height - overscanPx * 2f).coerceAtLeast(1f)
        val halfW = capsuleWidth * HALF_MULTIPLIER
        val halfH = capsuleHeight * HALF_MULTIPLIER
        runtimeShader.setFloatUniform(
            "uCenter",
            overscanPx + halfW,
            overscanPx + halfH,
        )
        runtimeShader.setFloatUniform("uHalfSize", halfW, halfH)
        runtimeShader.setFloatUniform("uRadius", halfH)
        runtimeShader.setFloatUniform("uRefraction", refractionPx)
        runtimeShader.setFloatUniform("uDispersion", LIQUID_DISPERSION)
        runtimeShader.setFloatUniform(
            "uTintColor",
            tintColor.red,
            tintColor.green,
            tintColor.blue,
            tintColor.alpha,
        )
        runtimeShader.setFloatUniform("uSpecular", specularIntensity)
        val blurEffect = AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
        val lensEffect = AndroidRenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
        return AndroidRenderEffect.createChainEffect(lensEffect, blurEffect).asComposeRenderEffect()
    }
}

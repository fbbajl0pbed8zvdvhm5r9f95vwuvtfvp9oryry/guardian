package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record BlendFunction(
    GlStateManager.SourceFactor sourceColor, GlStateManager.DestFactor destColor, GlStateManager.SourceFactor sourceAlpha, GlStateManager.DestFactor destAlpha
) {
    public static final BlendFunction LIGHTNING = new BlendFunction(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
    public static final BlendFunction GLINT = new BlendFunction(
        GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE
    );
    public static final BlendFunction OVERLAY = new BlendFunction(
        GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
    );
    public static final BlendFunction TRANSLUCENT = new BlendFunction(
        GlStateManager.SourceFactor.SRC_ALPHA,
        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
        GlStateManager.SourceFactor.ONE,
        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
    );
    public static final BlendFunction ADDITIVE = new BlendFunction(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
    public static final BlendFunction PANORAMA = new BlendFunction(
        GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
    );
    public static final BlendFunction ENTITY_OUTLINE_BLIT = new BlendFunction(
        GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE
    );

    public BlendFunction(GlStateManager.SourceFactor sourceFactor, GlStateManager.DestFactor destFactor) {
        this(sourceFactor, destFactor, sourceFactor, destFactor);
    }

    public void apply() {
        RenderSystem.blendFuncSeparate(this.sourceColor, this.destColor, this.sourceAlpha, this.destAlpha);
    }
}


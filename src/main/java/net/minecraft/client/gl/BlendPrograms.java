package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record BlendPrograms(
    GlStateManager.SrcFactor sourceColor, GlStateManager.DstFactor destColor, GlStateManager.SrcFactor sourceAlpha, GlStateManager.DstFactor destAlpha
) {
    public static final BlendPrograms SKY_LIGHTNING = new BlendPrograms(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
    public static final BlendPrograms EQUIPMENT_GLINT = new BlendPrograms(
        GlStateManager.SrcFactor.SRC_COLOR, GlStateManager.DstFactor.ONE, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE
    );
    public static final BlendPrograms POSITION_OVERLAY = new BlendPrograms(
        GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE, GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ZERO
    );
    public static final BlendPrograms TRANSLUCENT = new BlendPrograms(
        GlStateManager.SrcFactor.SRC_ALPHA,
        GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA,
        GlStateManager.SrcFactor.ONE,
        GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA
    );
    public static final BlendPrograms ADD_PROGRAM = new BlendPrograms(GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ONE);
    public static final BlendPrograms PANORAMIC = new BlendPrograms(
        GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ZERO
    );
    public static final BlendPrograms OUTLINES = new BlendPrograms(
        GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE
    );

    public BlendPrograms(GlStateManager.SrcFactor source, GlStateManager.DstFactor dest) {
        this(source, dest, source, dest);
    }

    public void init() {
        RenderSystem.blendFuncSeparate(this.sourceColor, this.destColor, this.sourceAlpha, this.destAlpha);
    }
}


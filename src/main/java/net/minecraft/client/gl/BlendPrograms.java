package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record BlendPrograms(SourceFactor sourceColor, DestFactor destColor, SourceFactor sourceAlpha, DestFactor destAlpha) {
    public static final BlendPrograms SKY_LIGHTNING = new BlendPrograms(SourceFactor.SRC_ALPHA, DestFactor.ONE);
    public static final BlendPrograms EQUIPMENT_GLINT = new BlendPrograms(SourceFactor.SRC_COLOR, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    public static final BlendPrograms POSITION_OVERLAY = new BlendPrograms(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ZERO);
    public static final BlendPrograms TRANSLUCENT = new BlendPrograms(
        SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA
    );
    public static final BlendPrograms ADD_PROGRAM = new BlendPrograms(SourceFactor.ONE, DestFactor.ONE);
    public static final BlendPrograms PANORAMIC = new BlendPrograms(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
    public static final BlendPrograms OUTLINES = new BlendPrograms(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE);

    public BlendPrograms(SourceFactor sourceFactor, DestFactor destFactor) {
        this(sourceFactor, destFactor, sourceFactor, destFactor);
    }
}


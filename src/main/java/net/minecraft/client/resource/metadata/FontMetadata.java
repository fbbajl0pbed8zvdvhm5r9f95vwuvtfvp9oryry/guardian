package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FontMetadata implements ResourceMetadataSection {
    private final float[] widths;
    private final float[] lefts;
    private final float[] spacings;

    public FontMetadata(float[] var1, float[] var2, float[] var3) {
        this.widths = var1;
        this.lefts = var2;
        this.spacings = var3;
    }
}


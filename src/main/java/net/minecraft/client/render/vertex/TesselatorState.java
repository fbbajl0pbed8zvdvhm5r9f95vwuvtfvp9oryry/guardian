package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TesselatorState {
    private final int[] buffer;
    private final int index;
    private final int vertexCount;
    private final boolean textured;
    private final boolean hasBrightness;
    private final boolean hasNormals;
    private final boolean colored;
    private final VertexFormat format;

    public TesselatorState(int[] var1, int var2, int var3, boolean var4, boolean var5, boolean var6, boolean var7, VertexFormat var8) {
        this.buffer = var1;
        this.index = var2;
        this.vertexCount = var3;
        this.textured = var4;
        this.hasBrightness = var5;
        this.hasNormals = var6;
        this.colored = var7;
        this.format = var8;
    }

    public int[] getBuffer() {
        return this.buffer;
    }

    public int getIndex() {
        return this.index;
    }

    public int getVertexCount() {
        return this.vertexCount;
    }

    public boolean hasTexture() {
        return this.textured;
    }

    public boolean hasBrightness() {
        return this.hasBrightness;
    }

    public boolean hasNormals() {
        return this.hasNormals;
    }

    public boolean hasColor() {
        return this.colored;
    }

    public VertexFormat getFormat() {
        return this.format;
    }
}


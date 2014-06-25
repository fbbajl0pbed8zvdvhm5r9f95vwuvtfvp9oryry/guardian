package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedQuad {
    protected final int[] vertices;
    protected final int tintIndex;
    protected final Direction face;

    public BakedQuad(int[] var1, int var2, Direction var3) {
        this.vertices = var1;
        this.tintIndex = var2;
        this.face = var3;
    }

    public int[] getVertices() {
        return this.vertices;
    }

    public boolean hasTint() {
        return this.tintIndex != -1;
    }

    public int getTintIndex() {
        return this.tintIndex;
    }

    public Direction getFace() {
        return this.face;
    }
}


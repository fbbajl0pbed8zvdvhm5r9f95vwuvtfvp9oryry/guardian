package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BlockElementFace {
    public static final Direction UNCULLED = null;
    public final Direction cullFace;
    public final int tintIndex;
    public final String texture;
    public final float[] coordinates;
    public final int rotation;

    public BlockElementFace(Direction var1, int var2, String var3, float[] var4, int var5) {
        this.cullFace = var1;
        this.tintIndex = var2;
        this.texture = var3;
        this.coordinates = var4;
        this.rotation = var5;
    }

    public float getU(int var1) {
        int var2 = (var1 + this.rotation / 90) % 4;
        return var2 != 0 && var2 != 1 ? this.coordinates[2] : this.coordinates[0];
    }

    public float getV(int var1) {
        int var2 = (var1 + this.rotation / 90) % 4;
        return var2 != 0 && var2 != 3 ? this.coordinates[3] : this.coordinates[1];
    }
}


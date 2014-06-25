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
    public final BlockElementTexture textureCoords;

    public BlockElementFace(Direction var1, int var2, String var3, BlockElementTexture var4) {
        this.cullFace = var1;
        this.tintIndex = var2;
        this.texture = var3;
        this.textureCoords = var4;
    }
}


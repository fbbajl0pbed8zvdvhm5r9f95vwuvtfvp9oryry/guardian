package net.minecraft.client.render.model.json;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ModelElementFace {
    public static final Direction NULL_DIRECTION = null;
    public final Direction cullFace;
    public final int tintIndex;
    public final String textureId;
    public final ModelElementTexture textureReference;

    public ModelElementFace(Direction var1, int var2, String var3, ModelElementTexture var4) {
        this.cullFace = var1;
        this.tintIndex = var2;
        this.textureId = var3;
        this.textureReference = var4;
    }
}


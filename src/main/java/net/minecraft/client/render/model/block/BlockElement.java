package net.minecraft.client.render.model.block;

import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelRotation;

@Environment(EnvType.CLIENT)
public abstract class BlockElement {
    protected final BlockModelElementType type;
    protected final Vector3f from;
    protected final Vector3f to;
    protected final Vector3f origin;
    protected final Vector3f rotation;
    protected final BlockElementFace[] faces;
    protected final Vector3f scaledRotation;

    public BlockElement(BlockModelElementType var1, Vector3f var2, Vector3f var3, Vector3f var4, Vector3f var5, Vector3f var6, BlockElementFace[] var7) {
        this.type = var1;
        this.from = var2;
        this.to = var3;
        this.origin = var4;
        this.rotation = var5;
        this.scaledRotation = var6;
        this.faces = var7;
    }

    public abstract void bake(BakedModel bakedModel, ModelRotation modelRotation);
}


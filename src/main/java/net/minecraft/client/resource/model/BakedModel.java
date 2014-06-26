package net.minecraft.client.resource.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedModel {
    private final List unculledFaces;
    private final List culledFaces;
    private final boolean ambientOcclusion;
    private final boolean gui3d;
    private final TextureAtlasSprite particleIcon;
    private final ModelTransformations transforms;

    public BakedModel(List var1, List var2, boolean var3, boolean var4, TextureAtlasSprite var5, ModelTransformations var6) {
        this.unculledFaces = var1;
        this.culledFaces = var2;
        this.ambientOcclusion = var3;
        this.gui3d = var4;
        this.particleIcon = var5;
        this.transforms = var6;
    }

    public List getQuads(Direction var1) {
        return var1 == null ? this.unculledFaces : (List)this.culledFaces.get(var1.ordinal());
    }

    public boolean useAmbientOcclusion() {
        return this.ambientOcclusion;
    }

    public boolean isGui3d() {
        return this.gui3d;
    }

    public TextureAtlasSprite getParticleIcon() {
        return this.particleIcon;
    }

    public ModelTransformations getTransformations() {
        return this.transforms;
    }
}


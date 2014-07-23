package net.minecraft.client.resource.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BasicBakedModel implements BakedModel {
    protected final List unculledFaces;
    protected final List culledFaces;
    protected final boolean ambientOcclusion;
    protected final boolean gui3d;
    protected final TextureAtlasSprite particleIcon;
    protected final ModelTransformations transforms;

    public BasicBakedModel(List var1, List var2, boolean var3, boolean var4, TextureAtlasSprite var5, ModelTransformations var6) {
        this.unculledFaces = var1;
        this.culledFaces = var2;
        this.ambientOcclusion = var3;
        this.gui3d = var4;
        this.particleIcon = var5;
        this.transforms = var6;
    }

    @Override
    public List getQuads(Direction var1) {
        return (List)this.culledFaces.get(var1.ordinal());
    }

    @Override
    public List getQuads() {
        return this.unculledFaces;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.ambientOcclusion;
    }

    @Override
    public boolean isGui3d() {
        return this.gui3d;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return this.particleIcon;
    }

    @Override
    public ModelTransformations getTransformations() {
        return this.transforms;
    }
}


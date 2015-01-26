package net.minecraft.client.resource.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BuiltInModel implements BakedModel {
    private ModelTransformations transformations;

    public BuiltInModel(ModelTransformations modelTransformations) {
        this.transformations = modelTransformations;
    }

    @Override
    public List<BakedQuad> getQuads(Direction direction) {
        return null;
    }

    @Override
    public List<BakedQuad> getQuads() {
        return null;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return null;
    }

    @Override
    public ModelTransformations getTransformations() {
        return this.transformations;
    }
}


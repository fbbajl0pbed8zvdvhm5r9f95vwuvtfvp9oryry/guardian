package net.minecraft.client.resource.model;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BuiltInModel implements BakedModel {
    private final ModelTransformations transformations;
    private final ItemOverrides overrides;
    private final TextureAtlasSprite f_31830560;

    public BuiltInModel(ModelTransformations modelTransformations, ItemOverrides itemOverrides, TextureAtlasSprite textureAtlasSprite) {
        this.transformations = modelTransformations;
        this.overrides = itemOverrides;
        this.f_31830560 = textureAtlasSprite;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, Random random) {
        return Collections.emptyList();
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
        return this.f_31830560;
    }

    @Override
    public ModelTransformations getTransformations() {
        return this.transformations;
    }

    @Override
    public ItemOverrides getItemOverrides() {
        return this.overrides;
    }
}


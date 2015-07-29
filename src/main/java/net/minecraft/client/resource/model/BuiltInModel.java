package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BuiltInModel implements BakedModel {
    private final ModelTransformations transformations;
    private final ItemOverrides overrides;

    public BuiltInModel(ModelTransformations modelTransformations, ItemOverrides itemOverrides) {
        this.transformations = modelTransformations;
        this.overrides = itemOverrides;
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos, Direction direction) {
        return null;
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos) {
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

    @Override
    public ItemOverrides getItemOverrides() {
        return this.overrides;
    }
}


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
public interface BakedModel {
    Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos, Direction direction);

    Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos);

    boolean useAmbientOcclusion();

    boolean isGui3d();

    boolean isCustomRenderer();

    TextureAtlasSprite getParticleIcon();

    ModelTransformations getTransformations();

    ItemOverrides getItemOverrides();
}


package net.minecraft.client.renderer.block.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public interface BlockStateModel {
    List<BakedQuad> getQuads(BlockState blockState, @Nullable Direction direction, RandomSource randomSource);

    boolean useAmbientOcclusion();

    TextureAtlasSprite particleIcon();

    @Environment(EnvType.CLIENT)
    interface Unbaked extends ResolvableModel {
        BlockStateModel bake(ModelBaker modelBaker);

        Object visualEqualityGroup(BlockState blockState);
    }
}


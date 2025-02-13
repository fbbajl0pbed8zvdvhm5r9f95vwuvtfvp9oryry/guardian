package net.minecraft.client.resources.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel implements BlockStateModel {
    private final WeightedList<BlockStateModel> list;
    private final boolean useAmbientOcclusion;
    private final TextureAtlasSprite particleIcon;

    public WeightedBakedModel(WeightedList<BlockStateModel> weightedList) {
        this.list = weightedList;
        BlockStateModel blockStateModel = weightedList.unwrap().getFirst().value();
        this.useAmbientOcclusion = blockStateModel.useAmbientOcclusion();
        this.particleIcon = blockStateModel.particleIcon();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.useAmbientOcclusion;
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return this.particleIcon;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState blockState, @Nullable Direction direction, RandomSource randomSource) {
        return this.list.getRandomOrThrow(randomSource).getQuads(blockState, direction, randomSource);
    }
}


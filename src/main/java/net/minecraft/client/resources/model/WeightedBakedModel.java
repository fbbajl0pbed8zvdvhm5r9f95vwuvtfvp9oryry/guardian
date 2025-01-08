package net.minecraft.client.resources.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel extends DelegateBakedModel {
    private final WeightedList<BakedModel> list;

    public WeightedBakedModel(WeightedList<BakedModel> weightedList) {
        super(weightedList.unwrap().getFirst().value());
        this.list = weightedList;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, RandomSource randomSource) {
        return this.list.getRandomOrThrow(randomSource).getQuads(blockState, direction, randomSource);
    }
}


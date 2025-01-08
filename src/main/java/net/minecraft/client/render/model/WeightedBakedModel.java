package net.minecraft.client.render.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel extends WrapperBakedModel {
    private final Pool<BakedModel> models;

    public WeightedBakedModel(Pool<BakedModel> models) {
        super(models.getEntries().getFirst().value());
        this.models = models;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, Random random) {
        return this.models.get(random).getQuads(state, face, random);
    }
}


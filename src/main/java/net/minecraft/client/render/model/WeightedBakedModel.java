package net.minecraft.client.render.model;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel implements BakedModel {
    private final Pool<BakedModel> models;
    private final boolean useAmbientOcclusion;
    private final Sprite particleSprite;

    public WeightedBakedModel(Pool<BakedModel> models) {
        this.models = models;
        BakedModel bakedModel = models.getEntries().getFirst().value();
        this.useAmbientOcclusion = bakedModel.useAmbientOcclusion();
        this.particleSprite = bakedModel.particleSprite();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.useAmbientOcclusion;
    }

    @Override
    public Sprite particleSprite() {
        return this.particleSprite;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, @Nullable Direction face, Random random) {
        return this.models.get(random).getQuads(state, face, random);
    }
}


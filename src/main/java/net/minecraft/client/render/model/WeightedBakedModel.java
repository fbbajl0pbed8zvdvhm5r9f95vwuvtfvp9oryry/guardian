package net.minecraft.client.render.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2538;
import net.minecraft.class_4801;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel implements BakedModel {
    private final int totalWeight;
    private final List modelItems;
    private final BakedModel model;

    public WeightedBakedModel(List var1) {
        this.modelItems = var1;
        this.totalWeight = Weighting.getRate(var1);
        this.model = ((class_2538)var1.get(0)).field_11341;
    }

    @Override
    public List getByDirection(Direction var1) {
        return this.model.getByDirection(var1);
    }

    @Override
    public List getQuads() {
        return this.model.getQuads();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.model.useAmbientOcclusion();
    }

    @Override
    public boolean hasDepth() {
        return this.model.hasDepth();
    }

    @Override
    public boolean isBuiltin() {
        return this.model.isBuiltin();
    }

    @Override
    public Sprite getParticleSprite() {
        return this.model.getParticleSprite();
    }

    @Override
    public class_4801 method_10377() {
        return this.model.method_10377();
    }

    public BakedModel method_10425(long var1) {
        return ((class_2538)Weighting.method_10886(this.modelItems, Math.abs((int)var1 >> 16) % this.totalWeight)).field_11341;
    }
}


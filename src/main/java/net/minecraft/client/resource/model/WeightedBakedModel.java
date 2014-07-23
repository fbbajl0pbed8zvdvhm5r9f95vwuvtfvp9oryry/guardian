package net.minecraft.client.resource.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel implements BakedModel {
    private final int totalWeight;
    private final List entries;
    private final BakedModel defaultModel;

    public WeightedBakedModel(List var1) {
        this.entries = var1;
        this.totalWeight = WeightedPicker.getTotalWeight(var1);
        this.defaultModel = ((WeightedBakedModel__ModelEntry)var1.get(0)).model;
    }

    @Override
    public List getQuads(Direction var1) {
        return this.defaultModel.getQuads(var1);
    }

    @Override
    public List getQuads() {
        return this.defaultModel.getQuads();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.defaultModel.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return this.defaultModel.isGui3d();
    }

    @Override
    public boolean isCustomRenderer() {
        return this.defaultModel.isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return this.defaultModel.getParticleIcon();
    }

    @Override
    public ModelTransformations getTransformations() {
        return this.defaultModel.getTransformations();
    }

    public BakedModel pick(long var1) {
        return ((WeightedBakedModel__ModelEntry)WeightedPicker.pick(this.entries, Math.abs((int)var1 >> 16) % this.totalWeight)).model;
    }
}


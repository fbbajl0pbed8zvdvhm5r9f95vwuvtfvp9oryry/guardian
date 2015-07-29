package net.minecraft.client.resource.model;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel implements BakedModel {
    private final int totalWeight;
    private final List<WeightedBakedModel.ModelEntry> entries;
    private final BakedModel defaultModel;

    public WeightedBakedModel(List<WeightedBakedModel.ModelEntry> list) {
        this.entries = list;
        this.totalWeight = WeightedPicker.getTotalWeight(list);
        this.defaultModel = list.get(0).model;
    }

    private BakedModel pick(BlockPos blockPos) {
        long l = blockPos == null ? 0L : MathHelper.hashCode(blockPos);
        return WeightedPicker.pick(this.entries, Math.abs((int)l >> 16) % this.totalWeight).model;
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos, Direction direction) {
        return this.pick(blockPos).getQuads(blockState, blockPos, direction);
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos) {
        return this.pick(blockPos).getQuads(blockState, blockPos);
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

    @Override
    public ItemOverrides getItemOverrides() {
        return this.defaultModel.getItemOverrides();
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private List<WeightedBakedModel.ModelEntry> entries = Lists.newArrayList();

        public WeightedBakedModel.Builder add(BakedModel bakedModel, int i) {
            this.entries.add(new WeightedBakedModel.ModelEntry(bakedModel, i));
            return this;
        }

        public WeightedBakedModel build() {
            Collections.sort(this.entries);
            return new WeightedBakedModel(this.entries);
        }

        public BakedModel first() {
            return this.entries.get(0).model;
        }
    }

    @Environment(EnvType.CLIENT)
    static class ModelEntry extends WeightedPicker.Entry implements Comparable<WeightedBakedModel.ModelEntry> {
        protected final BakedModel model;

        public ModelEntry(BakedModel bakedModel, int i) {
            super(i);
            this.model = bakedModel;
        }

        public int compareTo(WeightedBakedModel.ModelEntry modelEntry) {
            return ComparisonChain.start().compare(modelEntry.weight, this.weight).result();
        }

        @Override
        public String toString() {
            return "MyWeighedRandomItem{weight=" + this.weight + ", model=" + this.model + '}';
        }
    }
}


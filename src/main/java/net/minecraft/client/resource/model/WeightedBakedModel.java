package net.minecraft.client.resource.model;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel implements BakedModel {
    private final int totalWeight;
    private final List<WeightedBakedModel.ModelEntry> entries;
    private final BakedModel defaultModel;
    private final Random f_31603701 = new Random();

    public WeightedBakedModel(List<WeightedBakedModel.ModelEntry> list) {
        this.entries = list;
        this.totalWeight = WeightedPicker.getTotalWeight(list);
        this.defaultModel = list.get(0).model;
    }

    private BakedModel pick(long l) {
        this.f_31603701.setSeed(l);
        return WeightedPicker.pick(this.entries, this.f_31603701.nextInt(this.totalWeight)).model;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState blockState, Direction direction, long l) {
        return this.pick(l).getQuads(blockState, direction, l);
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


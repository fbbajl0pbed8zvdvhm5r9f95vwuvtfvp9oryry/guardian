package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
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

    public WeightedBakedModel(List<WeightedBakedModel.ModelEntry> list) {
        this.entries = list;
        this.totalWeight = WeightedPicker.getTotalWeight(list);
        this.defaultModel = list.get(0).model;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, Random random) {
        return WeightedPicker.pick(this.entries, Math.abs((int)random.nextLong()) % this.totalWeight).model.getQuads(blockState, direction, random);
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
        private final List<WeightedBakedModel.ModelEntry> entries = Lists.newArrayList();

        public WeightedBakedModel.Builder add(@Nullable BakedModel bakedModel, int i) {
            if (bakedModel != null) {
                this.entries.add(new WeightedBakedModel.ModelEntry(bakedModel, i));
            }

            return this;
        }

        @Nullable
        public BakedModel first() {
            if (this.entries.isEmpty()) {
                return null;
            } else {
                return this.entries.size() == 1 ? this.entries.get(0).model : new WeightedBakedModel(this.entries);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class ModelEntry extends WeightedPicker.Entry {
        protected final BakedModel model;

        public ModelEntry(BakedModel bakedModel, int i) {
            super(i);
            this.model = bakedModel;
        }
    }
}


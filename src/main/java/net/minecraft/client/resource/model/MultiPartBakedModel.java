package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.Hash.Strategy;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;
import org.apache.commons.lang3.tuple.Pair;

@Environment(EnvType.CLIENT)
public class MultiPartBakedModel implements BakedModel {
    private final List<Pair<Predicate<BlockState>, BakedModel>> selectors;
    protected final boolean ambientOcclusion;
    protected final boolean gui3d;
    protected final TextureAtlasSprite particleIcon;
    protected final ModelTransformations transforms;
    protected final ItemOverrides overrides;
    private final Map<BlockState, BitSet> selectorCache = new Object2ObjectOpenCustomHashMap<>(MultiPartBakedModel.C_87690392.INSTANCE);

    public MultiPartBakedModel(List<Pair<Predicate<BlockState>, BakedModel>> list) {
        this.selectors = list;
        BakedModel bakedModel = list.iterator().next().getRight();
        this.ambientOcclusion = bakedModel.useAmbientOcclusion();
        this.gui3d = bakedModel.isGui3d();
        this.particleIcon = bakedModel.getParticleIcon();
        this.transforms = bakedModel.getTransformations();
        this.overrides = bakedModel.getItemOverrides();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, Random random) {
        if (blockState == null) {
            return Collections.emptyList();
        }

        BitSet bitSet = this.selectorCache.get(blockState);
        if (bitSet == null) {
            bitSet = new BitSet();

            for (int i = 0; i < this.selectors.size(); i++) {
                Pair<Predicate<BlockState>, BakedModel> pair = this.selectors.get(i);
                if (pair.getLeft().test(blockState)) {
                    bitSet.set(i);
                }
            }

            this.selectorCache.put(blockState, bitSet);
        }

        List<BakedQuad> list = Lists.newArrayList();
        long l = random.nextLong();

        for (int j = 0; j < bitSet.length(); j++) {
            if (bitSet.get(j)) {
                list.addAll(this.selectors.get(j).getRight().getQuads(blockState, direction, new Random(l)));
            }
        }

        return list;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.ambientOcclusion;
    }

    @Override
    public boolean isGui3d() {
        return this.gui3d;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return this.particleIcon;
    }

    @Override
    public ModelTransformations getTransformations() {
        return this.transforms;
    }

    @Override
    public ItemOverrides getItemOverrides() {
        return this.overrides;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final List<Pair<Predicate<BlockState>, BakedModel>> selectors = Lists.newArrayList();

        public void add(Predicate<BlockState> predicate, BakedModel bakedModel) {
            this.selectors.add(Pair.of(predicate, bakedModel));
        }

        public BakedModel build() {
            return new MultiPartBakedModel(this.selectors);
        }
    }

    @Environment(EnvType.CLIENT)
    enum C_87690392 implements Strategy<BlockState> {
        INSTANCE;

        public int hashCode(BlockState blockState) {
            return System.identityHashCode(blockState);
        }

        public boolean equals(BlockState blockState, BlockState blockState2) {
            return blockState == blockState2;
        }
    }
}


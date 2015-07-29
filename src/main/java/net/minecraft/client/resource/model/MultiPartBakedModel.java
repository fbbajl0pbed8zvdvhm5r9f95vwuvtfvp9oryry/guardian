package net.minecraft.client.resource.model;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class MultiPartBakedModel implements BakedModel {
    private final Map<Predicate<BlockState>, BakedModel> selectors;
    protected final boolean ambientOcclusion;
    protected final boolean gui3d;
    protected final TextureAtlasSprite particleIcon;
    protected final ModelTransformations transforms;
    protected final ItemOverrides overrides;

    public MultiPartBakedModel(Map<Predicate<BlockState>, BakedModel> map) {
        this.selectors = map;
        BakedModel bakedModel = map.values().iterator().next();
        this.ambientOcclusion = bakedModel.useAmbientOcclusion();
        this.gui3d = bakedModel.isGui3d();
        this.particleIcon = bakedModel.getParticleIcon();
        this.transforms = bakedModel.getTransformations();
        this.overrides = bakedModel.getItemOverrides();
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos, Direction direction) {
        Iterable<BakedQuad> iterable = Collections.emptyList();
        BlockPos.Mutable mutable = new BlockPos.Mutable(0, 0, 0);
        if (blockPos != null) {
            mutable.set(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }

        if (blockState != null) {
            for (Entry<Predicate<BlockState>, BakedModel> entry : this.selectors.entrySet()) {
                mutable.set(mutable.getX() + 1, mutable.getY(), mutable.getZ());
                if (entry.getKey().apply(blockState)) {
                    iterable = Iterables.concat(iterable, entry.getValue().getQuads(blockState, mutable, direction));
                }
            }
        }

        return iterable;
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos) {
        Iterable<BakedQuad> iterable = Collections.emptyList();
        BlockPos.Mutable mutable = new BlockPos.Mutable(0, 0, 0);
        if (blockPos != null) {
            mutable.set(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }

        if (blockState != null) {
            for (Entry<Predicate<BlockState>, BakedModel> entry : this.selectors.entrySet()) {
                mutable.set(mutable.getX() + 1, mutable.getY(), mutable.getZ());
                if (entry.getKey().apply(blockState)) {
                    iterable = Iterables.concat(iterable, entry.getValue().getQuads(blockState, mutable));
                }
            }
        }

        return iterable;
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
        private Map<Predicate<BlockState>, BakedModel> selectors = Maps.newLinkedHashMap();

        public void add(Predicate<BlockState> predicate, BakedModel bakedModel) {
            this.selectors.put(predicate, bakedModel);
        }

        public BakedModel build() {
            return new MultiPartBakedModel(this.selectors);
        }
    }
}


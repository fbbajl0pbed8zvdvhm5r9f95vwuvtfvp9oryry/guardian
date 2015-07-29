package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BasicBakedModel implements BakedModel {
    protected final List<BakedQuad> unculledFaces;
    protected final List<List<BakedQuad>> culledFaces;
    protected final boolean ambientOcclusion;
    protected final boolean gui3d;
    protected final TextureAtlasSprite particleIcon;
    protected final ModelTransformations transforms;
    protected final ItemOverrides overrides;

    public BasicBakedModel(
        List<BakedQuad> list,
        List<List<BakedQuad>> list2,
        boolean bl,
        boolean bl2,
        TextureAtlasSprite textureAtlasSprite,
        ModelTransformations modelTransformations,
        ItemOverrides itemOverrides
    ) {
        this.unculledFaces = list;
        this.culledFaces = list2;
        this.ambientOcclusion = bl;
        this.gui3d = bl2;
        this.particleIcon = textureAtlasSprite;
        this.transforms = modelTransformations;
        this.overrides = itemOverrides;
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos, Direction direction) {
        return this.culledFaces.get(direction.ordinal());
    }

    @Override
    public Iterable<BakedQuad> getQuads(BlockState blockState, BlockPos blockPos) {
        return this.unculledFaces;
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
        private final List<BakedQuad> unculledFaces = Lists.newArrayList();
        private final List<List<BakedQuad>> culledFaces = Lists.newArrayListWithCapacity(6);
        private final ItemOverrides overrides;
        private final boolean ambientOcclusion;
        private TextureAtlasSprite particleIcon;
        private boolean gui3d;
        private ModelTransformations transforms;

        public Builder(BlockModel blockModel, ItemOverrides itemOverrides) {
            this(blockModel.usesAmbientOcclusion(), blockModel.isGui3d(), blockModel.getTransformations(), itemOverrides);
        }

        public Builder(BlockState blockState, BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, BlockPos blockPos) {
            this(bakedModel.useAmbientOcclusion(), bakedModel.isGui3d(), bakedModel.getTransformations(), bakedModel.getItemOverrides());
            this.particleIcon = bakedModel.getParticleIcon();

            for (Direction direction : Direction.values()) {
                this.culledMiningFaces(blockState, bakedModel, textureAtlasSprite, direction, blockPos);
            }

            this.unculledMiningFaces(blockState, bakedModel, textureAtlasSprite, blockPos);
        }

        private Builder(boolean bl, boolean bl2, ModelTransformations modelTransformations, ItemOverrides itemOverrides) {
            for (Direction direction : Direction.values()) {
                this.culledFaces.add(Lists.newArrayList());
            }

            this.overrides = itemOverrides;
            this.ambientOcclusion = bl;
            this.gui3d = bl2;
            this.transforms = modelTransformations;
        }

        private void culledMiningFaces(
            BlockState blockState, BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, Direction direction, BlockPos blockPos
        ) {
            for (BakedQuad bakedQuad : bakedModel.getQuads(blockState, blockPos, direction)) {
                this.culledFace(direction, new MiningQuad(bakedQuad, textureAtlasSprite));
            }
        }

        private void unculledMiningFaces(BlockState blockState, BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, BlockPos blockPos) {
            for (BakedQuad bakedQuad : bakedModel.getQuads(blockState, blockPos)) {
                this.unculledFace(new MiningQuad(bakedQuad, textureAtlasSprite));
            }
        }

        public BasicBakedModel.Builder culledFace(Direction direction, BakedQuad bakedQuad) {
            this.culledFaces.get(direction.ordinal()).add(bakedQuad);
            return this;
        }

        public BasicBakedModel.Builder unculledFace(BakedQuad bakedQuad) {
            this.unculledFaces.add(bakedQuad);
            return this;
        }

        public BasicBakedModel.Builder particleIcon(TextureAtlasSprite textureAtlasSprite) {
            this.particleIcon = textureAtlasSprite;
            return this;
        }

        public BakedModel build() {
            if (this.particleIcon == null) {
                throw new RuntimeException("Missing particle!");
            } else {
                return new BasicBakedModel(
                    this.unculledFaces, this.culledFaces, this.ambientOcclusion, this.gui3d, this.particleIcon, this.transforms, this.overrides
                );
            }
        }
    }
}


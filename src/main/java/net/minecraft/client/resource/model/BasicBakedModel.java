package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BasicBakedModel implements BakedModel {
    protected final List<BakedQuad> unculledFaces;
    protected final List<List<BakedQuad>> culledFaces;
    protected final boolean ambientOcclusion;
    protected final boolean gui3d;
    protected final TextureAtlasSprite particleIcon;
    protected final ModelTransformations transforms;

    public BasicBakedModel(
        List<BakedQuad> list,
        List<List<BakedQuad>> list2,
        boolean bl,
        boolean bl2,
        TextureAtlasSprite textureAtlasSprite,
        ModelTransformations modelTransformations
    ) {
        this.unculledFaces = list;
        this.culledFaces = list2;
        this.ambientOcclusion = bl;
        this.gui3d = bl2;
        this.particleIcon = textureAtlasSprite;
        this.transforms = modelTransformations;
    }

    @Override
    public List<BakedQuad> getQuads(Direction direction) {
        return this.culledFaces.get(direction.ordinal());
    }

    @Override
    public List<BakedQuad> getQuads() {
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

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final List<BakedQuad> unculledFaces = Lists.newArrayList();
        private final List<List<BakedQuad>> culledFaces = Lists.newArrayListWithCapacity(6);
        private final boolean ambientOcclusion;
        private TextureAtlasSprite particleIcon;
        private boolean gui3d;
        private ModelTransformations transforms;

        public Builder(BlockModel blockModel) {
            this(blockModel.usesAmbientOcclusion(), blockModel.isGui3d(), blockModel.getTransformations());
        }

        public Builder(BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite) {
            this(bakedModel.useAmbientOcclusion(), bakedModel.isGui3d(), bakedModel.getTransformations());
            this.particleIcon = bakedModel.getParticleIcon();

            for (Direction direction : Direction.values()) {
                this.culledMiningFaces(bakedModel, textureAtlasSprite, direction);
            }

            this.unculledMiningFaces(bakedModel, textureAtlasSprite);
        }

        private void culledMiningFaces(BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, Direction direction) {
            for (BakedQuad bakedQuad : bakedModel.getQuads(direction)) {
                this.culledFace(direction, new MiningQuad(bakedQuad, textureAtlasSprite));
            }
        }

        private void unculledMiningFaces(BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite) {
            for (BakedQuad bakedQuad : bakedModel.getQuads()) {
                this.unculledFace(new MiningQuad(bakedQuad, textureAtlasSprite));
            }
        }

        private Builder(boolean bl, boolean bl2, ModelTransformations modelTransformations) {
            for (Direction direction : Direction.values()) {
                this.culledFaces.add(Lists.newArrayList());
            }

            this.ambientOcclusion = bl;
            this.gui3d = bl2;
            this.transforms = modelTransformations;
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
                return new BasicBakedModel(this.unculledFaces, this.culledFaces, this.ambientOcclusion, this.gui3d, this.particleIcon, this.transforms);
            }
        }
    }
}


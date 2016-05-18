package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.ItemOverrides;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BasicBakedModel implements BakedModel {
    protected final List<BakedQuad> unculledFaces;
    protected final Map<Direction, List<BakedQuad>> culledFaces;
    protected final boolean ambientOcclusion;
    protected final boolean gui3d;
    protected final TextureAtlasSprite particleIcon;
    protected final ModelTransformations transforms;
    protected final ItemOverrides overrides;

    public BasicBakedModel(
        List<BakedQuad> list,
        Map<Direction, List<BakedQuad>> map,
        boolean bl,
        boolean bl2,
        TextureAtlasSprite textureAtlasSprite,
        ModelTransformations modelTransformations,
        ItemOverrides itemOverrides
    ) {
        this.unculledFaces = list;
        this.culledFaces = map;
        this.ambientOcclusion = bl;
        this.gui3d = bl2;
        this.particleIcon = textureAtlasSprite;
        this.transforms = modelTransformations;
        this.overrides = itemOverrides;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, long l) {
        return direction == null ? this.unculledFaces : this.culledFaces.get(direction);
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
        private final Map<Direction, List<BakedQuad>> culledFaces = Maps.newEnumMap(Direction.class);
        private final ItemOverrides overrides;
        private final boolean ambientOcclusion;
        private TextureAtlasSprite particleIcon;
        private final boolean gui3d;
        private final ModelTransformations transforms;

        public Builder(BlockModel blockModel, ItemOverrides itemOverrides) {
            this(blockModel.usesAmbientOcclusion(), blockModel.isGui3d(), blockModel.getTransformations(), itemOverrides);
        }

        public Builder(BlockState blockState, BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, BlockPos blockPos) {
            this(bakedModel.useAmbientOcclusion(), bakedModel.isGui3d(), bakedModel.getTransformations(), bakedModel.getItemOverrides());
            this.particleIcon = bakedModel.getParticleIcon();
            long l = MathHelper.hashCode(blockPos);

            for (Direction direction : Direction.values()) {
                this.culledMiningFaces(blockState, bakedModel, textureAtlasSprite, direction, l);
            }

            this.unculledMiningFaces(blockState, bakedModel, textureAtlasSprite, l);
        }

        private Builder(boolean bl, boolean bl2, ModelTransformations modelTransformations, ItemOverrides itemOverrides) {
            for (Direction direction : Direction.values()) {
                this.culledFaces.put(direction, Lists.newArrayList());
            }

            this.overrides = itemOverrides;
            this.ambientOcclusion = bl;
            this.gui3d = bl2;
            this.transforms = modelTransformations;
        }

        private void culledMiningFaces(BlockState blockState, BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, Direction direction, long l) {
            for (BakedQuad bakedQuad : bakedModel.getQuads(blockState, direction, l)) {
                this.culledFace(direction, new MiningQuad(bakedQuad, textureAtlasSprite));
            }
        }

        private void unculledMiningFaces(BlockState blockState, BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, long l) {
            for (BakedQuad bakedQuad : bakedModel.getQuads(blockState, null, l)) {
                this.unculledFace(new MiningQuad(bakedQuad, textureAtlasSprite));
            }
        }

        public BasicBakedModel.Builder culledFace(Direction direction, BakedQuad bakedQuad) {
            this.culledFaces.get(direction).add(bakedQuad);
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


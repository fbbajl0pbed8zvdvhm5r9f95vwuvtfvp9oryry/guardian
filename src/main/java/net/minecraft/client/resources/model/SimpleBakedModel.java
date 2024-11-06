package net.minecraft.client.resources.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class SimpleBakedModel implements BakedModel {
    public static final String PARTICLE_TEXTURE_REFERENCE = "particle";
    private final List<BakedQuad> unculledFaces;
    private final Map<Direction, List<BakedQuad>> culledFaces;
    private final boolean hasAmbientOcclusion;
    private final boolean isGui3d;
    private final boolean usesBlockLight;
    private final TextureAtlasSprite particleIcon;
    private final ItemTransforms transforms;

    public SimpleBakedModel(
        List<BakedQuad> list,
        Map<Direction, List<BakedQuad>> map,
        boolean bl,
        boolean bl2,
        boolean bl3,
        TextureAtlasSprite textureAtlasSprite,
        ItemTransforms itemTransforms
    ) {
        this.unculledFaces = list;
        this.culledFaces = map;
        this.hasAmbientOcclusion = bl;
        this.isGui3d = bl3;
        this.usesBlockLight = bl2;
        this.particleIcon = textureAtlasSprite;
        this.transforms = itemTransforms;
    }

    public static BakedModel bakeElements(
        List<BlockElement> list,
        TextureSlots textureSlots,
        SpriteGetter spriteGetter,
        ModelState modelState,
        boolean bl,
        boolean bl2,
        boolean bl3,
        ItemTransforms itemTransforms
    ) {
        TextureAtlasSprite textureAtlasSprite = findSprite(spriteGetter, textureSlots, "particle");
        SimpleBakedModel.Builder builder = new SimpleBakedModel.Builder(bl, bl2, bl3, itemTransforms).particle(textureAtlasSprite);

        for (BlockElement blockElement : list) {
            for (Direction direction : blockElement.faces.keySet()) {
                BlockElementFace blockElementFace = blockElement.faces.get(direction);
                TextureAtlasSprite textureAtlasSprite2 = findSprite(spriteGetter, textureSlots, blockElementFace.texture());
                if (blockElementFace.cullForDirection() == null) {
                    builder.addUnculledFace(bakeFace(blockElement, blockElementFace, textureAtlasSprite2, direction, modelState));
                } else {
                    builder.addCulledFace(
                        Direction.rotate(modelState.getRotation().getMatrix(), blockElementFace.cullForDirection()),
                        bakeFace(blockElement, blockElementFace, textureAtlasSprite2, direction, modelState)
                    );
                }
            }
        }

        return builder.build();
    }

    private static BakedQuad bakeFace(
        BlockElement blockElement, BlockElementFace blockElementFace, TextureAtlasSprite textureAtlasSprite, Direction direction, ModelState modelState
    ) {
        return FaceBakery.bakeQuad(
            blockElement.from,
            blockElement.to,
            blockElementFace,
            textureAtlasSprite,
            direction,
            modelState,
            blockElement.rotation,
            blockElement.shade,
            blockElement.lightEmission
        );
    }

    private static TextureAtlasSprite findSprite(SpriteGetter spriteGetter, TextureSlots textureSlots, String string) {
        Material material = textureSlots.getMaterial(string);
        return material != null ? spriteGetter.get(material) : spriteGetter.reportMissingReference(string);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, RandomSource randomSource) {
        return direction == null ? this.unculledFaces : this.culledFaces.get(direction);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.hasAmbientOcclusion;
    }

    @Override
    public boolean isGui3d() {
        return this.isGui3d;
    }

    @Override
    public boolean usesBlockLight() {
        return this.usesBlockLight;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return this.particleIcon;
    }

    @Override
    public ItemTransforms getTransforms() {
        return this.transforms;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final ImmutableList.Builder<BakedQuad> unculledFaces = ImmutableList.builder();
        private final EnumMap<Direction, ImmutableList.Builder<BakedQuad>> culledFaces = Maps.newEnumMap(Direction.class);
        private final boolean hasAmbientOcclusion;
        @Nullable
        private TextureAtlasSprite particleIcon;
        private final boolean usesBlockLight;
        private final boolean isGui3d;
        private final ItemTransforms transforms;

        public Builder(boolean bl, boolean bl2, boolean bl3, ItemTransforms itemTransforms) {
            this.hasAmbientOcclusion = bl;
            this.usesBlockLight = bl2;
            this.isGui3d = bl3;
            this.transforms = itemTransforms;

            for (Direction direction : Direction.values()) {
                this.culledFaces.put(direction, ImmutableList.builder());
            }
        }

        public SimpleBakedModel.Builder addCulledFace(Direction direction, BakedQuad bakedQuad) {
            this.culledFaces.get(direction).add(bakedQuad);
            return this;
        }

        public SimpleBakedModel.Builder addUnculledFace(BakedQuad bakedQuad) {
            this.unculledFaces.add(bakedQuad);
            return this;
        }

        public SimpleBakedModel.Builder particle(TextureAtlasSprite textureAtlasSprite) {
            this.particleIcon = textureAtlasSprite;
            return this;
        }

        public SimpleBakedModel.Builder item() {
            return this;
        }

        public BakedModel build() {
            if (this.particleIcon == null) {
                throw new RuntimeException("Missing particle!");
            }

            Map<Direction, List<BakedQuad>> map = Maps.transformValues(this.culledFaces, ImmutableList.Builder::build);
            return new SimpleBakedModel(
                this.unculledFaces.build(), new EnumMap<>(map), this.hasAmbientOcclusion, this.usesBlockLight, this.isGui3d, this.particleIcon, this.transforms
            );
        }
    }
}


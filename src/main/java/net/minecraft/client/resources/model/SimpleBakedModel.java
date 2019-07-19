package net.minecraft.client.resources.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.BreakingQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class SimpleBakedModel implements BakedModel {
    protected final List<BakedQuad> unculledFaces;
    protected final Map<Direction, List<BakedQuad>> culledFaces;
    protected final boolean hasAmbientOcclusion;
    protected final boolean isGui3d;
    protected final TextureAtlasSprite particleIcon;
    protected final ItemTransforms transforms;
    protected final ItemOverrides overrides;

    public SimpleBakedModel(List<BakedQuad> list, Map<Direction, List<BakedQuad>> map, boolean bl, boolean bl2, TextureAtlasSprite textureAtlasSprite, ItemTransforms itemTransforms, ItemOverrides itemOverrides) {
        this.unculledFaces = list;
        this.culledFaces = map;
        this.hasAmbientOcclusion = bl;
        this.isGui3d = bl2;
        this.particleIcon = textureAtlasSprite;
        this.transforms = itemTransforms;
        this.overrides = itemOverrides;
    }

    public List<BakedQuad> getQuads(@Nullable BlockState blockState, @Nullable Direction direction, Random random) {
        return direction == null ? this.unculledFaces : (List)this.culledFaces.get(direction);
    }

    public boolean useAmbientOcclusion() {
        return this.hasAmbientOcclusion;
    }

    public boolean isGui3d() {
        return this.isGui3d;
    }

    public boolean isCustomRenderer() {
        return false;
    }

    public TextureAtlasSprite getParticleIcon() {
        return this.particleIcon;
    }

    public ItemTransforms getTransforms() {
        return this.transforms;
    }

    public ItemOverrides getOverrides() {
        return this.overrides;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final List<BakedQuad> unculledFaces;
        private final Map<Direction, List<BakedQuad>> culledFaces;
        private final ItemOverrides overrides;
        private final boolean hasAmbientOcclusion;
        private TextureAtlasSprite particleIcon;
        private final boolean isGui3d;
        private final ItemTransforms transforms;

        public Builder(BlockModel blockModel, ItemOverrides itemOverrides) {
            this(blockModel.hasAmbientOcclusion(), blockModel.isGui3d(), blockModel.getTransforms(), itemOverrides);
        }

        public Builder(BlockState blockState, BakedModel bakedModel, TextureAtlasSprite textureAtlasSprite, Random random, long l) {
            this(bakedModel.useAmbientOcclusion(), bakedModel.isGui3d(), bakedModel.getTransforms(), bakedModel.getOverrides());
            this.particleIcon = bakedModel.getParticleIcon();
            Direction[] var7 = Direction.values();
            int var8 = var7.length;

            for(int var9 = 0; var9 < var8; ++var9) {
                Direction direction = var7[var9];
                random.setSeed(l);
                Iterator var11 = bakedModel.getQuads(blockState, direction, random).iterator();

                while(var11.hasNext()) {
                    BakedQuad bakedQuad = (BakedQuad)var11.next();
                    this.addCulledFace(direction, new BreakingQuad(bakedQuad, textureAtlasSprite));
                }
            }

            random.setSeed(l);
            Iterator var13 = bakedModel.getQuads(blockState, (Direction)null, random).iterator();

            while(var13.hasNext()) {
                BakedQuad bakedQuad2 = (BakedQuad)var13.next();
                this.addUnculledFace(new BreakingQuad(bakedQuad2, textureAtlasSprite));
            }

        }

        private Builder(boolean bl, boolean bl2, ItemTransforms itemTransforms, ItemOverrides itemOverrides) {
            this.unculledFaces = Lists.newArrayList();
            this.culledFaces = Maps.newEnumMap(Direction.class);
            Direction[] var5 = Direction.values();
            int var6 = var5.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                Direction direction = var5[var7];
                this.culledFaces.put(direction, Lists.newArrayList());
            }

            this.overrides = itemOverrides;
            this.hasAmbientOcclusion = bl;
            this.isGui3d = bl2;
            this.transforms = itemTransforms;
        }

        public Builder addCulledFace(Direction direction, BakedQuad bakedQuad) {
            ((List)this.culledFaces.get(direction)).add(bakedQuad);
            return this;
        }

        public Builder addUnculledFace(BakedQuad bakedQuad) {
            this.unculledFaces.add(bakedQuad);
            return this;
        }

        public Builder particle(TextureAtlasSprite textureAtlasSprite) {
            this.particleIcon = textureAtlasSprite;
            return this;
        }

        public BakedModel build() {
            if (this.particleIcon == null) {
                throw new RuntimeException("Missing particle!");
            } else {
                return new SimpleBakedModel(this.unculledFaces, this.culledFaces, this.hasAmbientOcclusion, this.isGui3d, this.particleIcon, this.transforms, this.overrides);
            }
        }
    }
}


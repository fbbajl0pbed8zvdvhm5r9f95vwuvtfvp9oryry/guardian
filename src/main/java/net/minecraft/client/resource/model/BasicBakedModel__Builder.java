package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.ModelTransformation;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BasicBakedModel__Builder {
    private final List unculledFaces = Lists.newArrayList();
    private final List culledFaces = Lists.newArrayListWithCapacity(6);
    private final boolean ambientOcclusion;
    private TextureAtlasSprite particleIcon;
    private boolean gui3d;
    private ModelTransformations transforms;

    public BasicBakedModel__Builder(BlockModel var1) {
        this(
            var1.usesAmbientOcclusion(),
            var1.isGui3d(),
            new ModelTransformations(
                var1.getThirdPersonTransformation(), var1.getFirstPersonTransformation(), var1.getHeadTransformation(), var1.getGuiTransformation()
            )
        );
        if (var1.getThirdPersonTransformation() != ModelTransformation.NONE) {
            System.out.print("");
        }
    }

    public BasicBakedModel__Builder(BakedModel var1, TextureAtlasSprite var2) {
        this(var1.useAmbientOcclusion(), var1.isGui3d(), var1.getTransformations());
        this.particleIcon = var1.getParticleIcon();

        for (Direction var6 : Direction.values()) {
            this.culledMiningFaces(var1, var2, var6);
        }

        this.unculledMiningFaces(var1, var2);
    }

    private void culledMiningFaces(BakedModel var1, TextureAtlasSprite var2, Direction var3) {
        for (BakedQuad var5 : var1.getQuads(var3)) {
            this.culledFace(var3, new MiningQuad(var5, var2));
        }
    }

    private void unculledMiningFaces(BakedModel var1, TextureAtlasSprite var2) {
        for (BakedQuad var4 : var1.getQuads()) {
            this.unculledFace(new MiningQuad(var4, var2));
        }
    }

    private BasicBakedModel__Builder(boolean var1, boolean var2, ModelTransformations var3) {
        for (Direction var7 : Direction.values()) {
            this.culledFaces.add(Lists.newArrayList());
        }

        this.ambientOcclusion = var1;
        this.gui3d = var2;
        this.transforms = var3;
    }

    public BasicBakedModel__Builder culledFace(Direction var1, BakedQuad var2) {
        ((List)this.culledFaces.get(var1.ordinal())).add(var2);
        return this;
    }

    public BasicBakedModel__Builder unculledFace(BakedQuad var1) {
        this.unculledFaces.add(var1);
        return this;
    }

    public BasicBakedModel__Builder particleIcon(TextureAtlasSprite var1) {
        this.particleIcon = var1;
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


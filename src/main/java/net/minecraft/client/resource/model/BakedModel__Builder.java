package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.BlockElementFace;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedModel__Builder {
    private final List unculledFaces = Lists.newArrayList();
    private final List culledFaces = Lists.newArrayListWithCapacity(6);
    private final boolean ambientOcclusion;
    private TextureAtlasSprite particleIcon;
    private boolean f_52156782;
    private boolean gui3d;

    public BakedModel__Builder(BlockModel var1) {
        this(var1.usesAmbientOcclusion(), var1.isGui3d());

        for (Direction var5 : Direction.values()) {
            this.culledFaces.add(Lists.newArrayList());
        }
    }

    public BakedModel__Builder(BakedModel var1, TextureAtlasSprite var2) {
        this(BakedModel.m_74191388(var1), var1.isGui3d());
        this.particleIcon = BakedModel.m_97521290(var1);

        for (Direction var6 : Direction.values()) {
            this.culledMiningFaces(var1, var2, var6);
        }

        this.culledMiningFaces(var1, var2, null);
    }

    private void culledMiningFaces(BakedModel var1, TextureAtlasSprite var2, Direction var3) {
        for (BakedQuad var5 : var1.getQuads(var3)) {
            int[] var6 = var5.getVertices();
            int[] var7 = new int[var6.length];
            System.arraycopy(var6, 0, var7, 0, var6.length);
            BakedQuad var8 = new BakedQuad(var7, var5.getTintIndex(), var2);
            var8.calculateTextureCoords();
            this.culledFace(var3, var8);
        }
    }

    private BakedModel__Builder(boolean var1, boolean var2) {
        for (Direction var6 : Direction.values()) {
            this.culledFaces.add(Lists.newArrayList());
        }

        this.ambientOcclusion = var1;
        this.gui3d = var2;
    }

    public BakedModel__Builder culledFace(Direction var1, BakedQuad var2) {
        if (var1 == BlockElementFace.UNCULLED) {
            this.unculledFaces.add(var2);
        } else {
            ((List)this.culledFaces.get(var1.ordinal())).add(var2);
        }

        return this;
    }

    public BakedModel__Builder particleIcon(TextureAtlasSprite var1) {
        this.particleIcon = var1;
        return this;
    }

    public BakedModel build() {
        if (this.particleIcon == null) {
            throw new RuntimeException("Missing particle!");
        } else {
            return new BakedModel(this.unculledFaces, this.culledFaces, this.ambientOcclusion, this.gui3d, this.particleIcon, this.f_52156782);
        }
    }
}


package net.minecraft;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.ClampedTexture;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.FilteredTexture;
import net.minecraft.client.texture.TextureType;

@Environment(EnvType.CLIENT)
public class class_10868 extends DrawableTexture {
    protected final int field_57882;
    private final Int2IntMap field_57885 = new Int2IntOpenHashMap();
    protected boolean field_57883;
    protected boolean field_57884 = true;

    protected class_10868(String string, TextureType textureType, int i, int j, int k, int l) {
        super(string, textureType, i, j, k);
        this.field_57882 = l;
    }

    @Override
    public void close() {
        if (!this.field_57883) {
            this.field_57883 = true;
            GlStateManager._deleteTexture(this.field_57882);

            for (int i : this.field_57885.values()) {
                GlStateManager._glDeleteFramebuffers(i);
            }
        }
    }

    public int method_68426(class_10874 lvt1, @Nullable DrawableTexture drawableTexture) {
        int i = drawableTexture == null ? 0 : ((class_10868)drawableTexture).field_57882;
        return this.field_57885.computeIfAbsent(i, j -> {
            int k = lvt1.method_68431();
            lvt1.method_68432(k, this.field_57882, i, 0);
            return k;
        });
    }

    public void method_68424() {
        if (this.field_57884) {
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_S, GlConst.toGl(this.clampedU));
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_T, GlConst.toGl(this.clampedV));
            switch (this.nearFilter) {
                case NEAREST:
                    GlStateManager._texParameter(
                        GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, this.hasMipmap ? GlConst.GL_NEAREST_MIPMAP_LINEAR : GlConst.GL_NEAREST
                    );
                    break;
                case LINEAR:
                    GlStateManager._texParameter(
                        GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, this.hasMipmap ? GlConst.GL_LINEAR_MIPMAP_LINEAR : GlConst.GL_LINEAR
                    );
            }

            switch (this.farFilter) {
                case NEAREST:
                    GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_NEAREST);
                    break;
                case LINEAR:
                    GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_LINEAR);
            }

            this.field_57884 = false;
        }
    }

    public int method_68427() {
        return this.field_57882;
    }

    @Override
    public void setClamp(ClampedTexture u, ClampedTexture v) {
        super.setClamp(u, v);
        this.field_57884 = true;
    }

    @Override
    public void setFilter(FilteredTexture near, FilteredTexture far, boolean hasMipMap) {
        super.setFilter(near, far, hasMipMap);
        this.field_57884 = true;
    }
}


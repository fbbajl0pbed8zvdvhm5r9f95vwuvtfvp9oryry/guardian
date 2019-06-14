package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.entity.decoration.Motive;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_7884982;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PaintingRenderer extends EntityRenderer<PaintingEntity> {
    public PaintingRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(PaintingEntity paintingEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.translated(d, e, f);
        GlStateManager.rotatef(180.0F - g, 0.0F, 1.0F, 0.0F);
        GlStateManager.enableRescaleNormal();
        this.bindTexture(paintingEntity);
        Motive motive = paintingEntity.motive;
        float i = 0.0625F;
        GlStateManager.scalef(0.0625F, 0.0625F, 0.0625F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(paintingEntity));
        }

        C_7884982 c_7884982 = Minecraft.getInstance().m_9638941();
        this.renderPainting(paintingEntity, motive.getWidth(), motive.getHeightOffset(), c_7884982.m_7800145(motive), c_7884982.m_5913155());
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(paintingEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(PaintingEntity paintingEntity) {
        return TextureAtlas.f_2300071;
    }

    private void renderPainting(PaintingEntity paintingEntity, int i, int j, TextureAtlasSprite textureAtlasSprite, TextureAtlasSprite textureAtlasSprite2) {
        float f = -i / 2.0F;
        float g = -j / 2.0F;
        float h = 0.5F;
        float k = textureAtlasSprite2.getUMin();
        float l = textureAtlasSprite2.getUMax();
        float m = textureAtlasSprite2.getVMin();
        float n = textureAtlasSprite2.getVMax();
        float o = textureAtlasSprite2.getUMin();
        float p = textureAtlasSprite2.getUMax();
        float q = textureAtlasSprite2.getVMin();
        float r = textureAtlasSprite2.getV(1.0);
        float s = textureAtlasSprite2.getUMin();
        float t = textureAtlasSprite2.getU(1.0);
        float u = textureAtlasSprite2.getVMin();
        float v = textureAtlasSprite2.getVMax();
        int w = i / 16;
        int x = j / 16;
        double d = 16.0 / w;
        double e = 16.0 / x;

        for (int y = 0; y < w; y++) {
            for (int z = 0; z < x; z++) {
                float ab = f + (y + 1) * 16;
                float bb = f + y * 16;
                float cb = g + (z + 1) * 16;
                float db = g + z * 16;
                this.applyBrightness(paintingEntity, (ab + bb) / 2.0F, (cb + db) / 2.0F);
                float eb = textureAtlasSprite.getU(d * (w - y));
                float fb = textureAtlasSprite.getU(d * (w - (y + 1)));
                float gb = textureAtlasSprite.getV(e * (x - z));
                float hb = textureAtlasSprite.getV(e * (x - (z + 1)));
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBuffer();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
                bufferBuilder.vertex(ab, db, -0.5).texture(fb, gb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(bb, db, -0.5).texture(eb, gb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, -0.5).texture(eb, hb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, -0.5).texture(fb, hb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, 0.5).texture(k, m).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, 0.5).texture(l, m).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(bb, db, 0.5).texture(l, n).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(ab, db, 0.5).texture(k, n).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, -0.5).texture(o, q).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, -0.5).texture(p, q).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, 0.5).texture(p, r).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, 0.5).texture(o, r).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, 0.5).texture(o, q).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, 0.5).texture(p, q).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, -0.5).texture(p, r).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, -0.5).texture(o, r).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, 0.5).texture(t, u).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, 0.5).texture(t, v).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, -0.5).texture(s, v).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, -0.5).texture(s, u).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, -0.5).texture(t, u).normal(1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, -0.5).texture(t, v).normal(1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, 0.5).texture(s, v).normal(1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, 0.5).texture(s, u).normal(1.0F, 0.0F, 0.0F).nextVertex();
                tessellator.end();
            }
        }
    }

    private void applyBrightness(PaintingEntity paintingEntity, float f, float g) {
        int i = MathHelper.floor(paintingEntity.x);
        int j = MathHelper.floor(paintingEntity.y + g / 16.0F);
        int k = MathHelper.floor(paintingEntity.z);
        Direction direction = paintingEntity.getHorizontalFacing();
        if (direction == Direction.NORTH) {
            i = MathHelper.floor(paintingEntity.x + f / 16.0F);
        }

        if (direction == Direction.WEST) {
            k = MathHelper.floor(paintingEntity.z - f / 16.0F);
        }

        if (direction == Direction.SOUTH) {
            i = MathHelper.floor(paintingEntity.x - f / 16.0F);
        }

        if (direction == Direction.EAST) {
            k = MathHelper.floor(paintingEntity.z + f / 16.0F);
        }

        int l = this.dispatcher.world.getLightColor(new BlockPos(i, j, k), 0);
        int m = l % 65536;
        int n = l / 65536;
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, m, n);
        GlStateManager.color3f(1.0F, 1.0F, 1.0F);
    }
}


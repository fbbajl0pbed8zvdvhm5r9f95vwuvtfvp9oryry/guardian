package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.decoration.Motive;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PaintingRenderer extends EntityRenderer<PaintingEntity> {
    private static final Identifier PAINTINGS_LOCATION = new Identifier("textures/painting/paintings_kristoffer_zetterstrand.png");

    public PaintingRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(PaintingEntity paintingEntity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        GlStateManager.m_89474766(d, e, f);
        GlStateManager.m_51248307(180.0F - g, 0.0F, 1.0F, 0.0F);
        GlStateManager.enableRescaleNormal();
        this.bindTexture(paintingEntity);
        Motive motive = paintingEntity.motive;
        float i = 0.0625F;
        GlStateManager.m_77345436(0.0625F, 0.0625F, 0.0625F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(paintingEntity));
        }

        this.renderPainting(paintingEntity, motive.getWidth(), motive.getHeight(), motive.getWidthOffset(), motive.getHeightOffset());
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.m_23590488();
        super.render(paintingEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(PaintingEntity paintingEntity) {
        return PAINTINGS_LOCATION;
    }

    private void renderPainting(PaintingEntity paintingEntity, int i, int j, int k, int l) {
        float f = -i / 2.0F;
        float g = -j / 2.0F;
        float h = 0.5F;
        float m = 0.75F;
        float n = 0.8125F;
        float o = 0.0F;
        float p = 0.0625F;
        float q = 0.75F;
        float r = 0.8125F;
        float s = 0.001953125F;
        float t = 0.001953125F;
        float u = 0.7519531F;
        float v = 0.7519531F;
        float w = 0.0F;
        float x = 0.0625F;

        for (int y = 0; y < i / 16; y++) {
            for (int z = 0; z < j / 16; z++) {
                float ab = f + (y + 1) * 16;
                float bb = f + y * 16;
                float cb = g + (z + 1) * 16;
                float db = g + z * 16;
                this.applyBrightness(paintingEntity, (ab + bb) / 2.0F, (cb + db) / 2.0F);
                float eb = (k + i - y * 16) / 256.0F;
                float fb = (k + i - (y + 1) * 16) / 256.0F;
                float gb = (l + j - z * 16) / 256.0F;
                float hb = (l + j - (z + 1) * 16) / 256.0F;
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuffer();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
                bufferBuilder.vertex(ab, db, -0.5).texture(fb, gb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(bb, db, -0.5).texture(eb, gb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, -0.5).texture(eb, hb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, -0.5).texture(fb, hb).normal(0.0F, 0.0F, -1.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, 0.5).texture(0.75, 0.0).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, 0.5).texture(0.8125, 0.0).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(bb, db, 0.5).texture(0.8125, 0.0625).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(ab, db, 0.5).texture(0.75, 0.0625).normal(0.0F, 0.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, -0.5).texture(0.75, 0.001953125).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, -0.5).texture(0.8125, 0.001953125).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, 0.5).texture(0.8125, 0.001953125).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, 0.5).texture(0.75, 0.001953125).normal(0.0F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, 0.5).texture(0.75, 0.001953125).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, 0.5).texture(0.8125, 0.001953125).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, -0.5).texture(0.8125, 0.001953125).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, -0.5).texture(0.75, 0.001953125).normal(0.0F, -1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, 0.5).texture(0.7519531F, 0.0).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, 0.5).texture(0.7519531F, 0.0625).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, db, -0.5).texture(0.7519531F, 0.0625).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(ab, cb, -0.5).texture(0.7519531F, 0.0).normal(-1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, -0.5).texture(0.7519531F, 0.0).normal(1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, -0.5).texture(0.7519531F, 0.0625).normal(1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, db, 0.5).texture(0.7519531F, 0.0625).normal(1.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(bb, cb, 0.5).texture(0.7519531F, 0.0).normal(1.0F, 0.0F, 0.0F).nextVertex();
                tesselator.end();
            }
        }
    }

    private void applyBrightness(PaintingEntity paintingEntity, float f, float g) {
        int i = MathHelper.floor(paintingEntity.x);
        int j = MathHelper.floor(paintingEntity.y + g / 16.0F);
        int k = MathHelper.floor(paintingEntity.z);
        Direction direction = paintingEntity.dir;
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
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, m, n);
        GlStateManager.m_38257475(1.0F, 1.0F, 1.0F);
    }
}


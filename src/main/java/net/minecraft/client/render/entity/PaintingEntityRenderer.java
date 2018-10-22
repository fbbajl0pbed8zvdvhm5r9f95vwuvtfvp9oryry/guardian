package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.decoration.painting.Painting;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PaintingEntityRenderer extends EntityRenderer<PaintingEntity> {
    private static final Identifier field_6511 = new Identifier("textures/painting/paintings_kristoffer_zetterstrand.png");

    public PaintingEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(PaintingEntity paintingEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(d, e, f);
        GlStateManager.rotate(180.0F - g, 0.0F, 1.0F, 0.0F);
        GlStateManager.enableRescaleNormal();
        this.bindTexture(paintingEntity);
        Painting painting = paintingEntity.field_3380;
        float i = 0.0625F;
        GlStateManager.scale(0.0625F, 0.0625F, 0.0625F);
        if (this.field_13631) {
            GlStateManager.enableColorMaterial();
            GlStateManager.method_12309(this.method_12454(paintingEntity));
        }

        this.method_1577(paintingEntity, painting.method_15840(), painting.method_15841(), painting.method_15842(), painting.method_15843());
        if (this.field_13631) {
            GlStateManager.method_12315();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(paintingEntity, d, e, f, g, h);
    }

    protected Identifier getTexture(PaintingEntity paintingEntity) {
        return field_6511;
    }

    private void method_1577(PaintingEntity paintingEntity, int i, int j, int k, int l) {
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
                this.method_1576(paintingEntity, (ab + bb) / 2.0F, (cb + db) / 2.0F);
                float eb = (k + i - y * 16) / 256.0F;
                float fb = (k + i - (y + 1) * 16) / 256.0F;
                float gb = (l + j - z * 16) / 256.0F;
                float hb = (l + j - (z + 1) * 16) / 256.0F;
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBuffer();
                bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE_NORMAL);
                bufferBuilder.vertex(ab, db, -0.5).texture(fb, gb).normal(0.0F, 0.0F, -1.0F).next();
                bufferBuilder.vertex(bb, db, -0.5).texture(eb, gb).normal(0.0F, 0.0F, -1.0F).next();
                bufferBuilder.vertex(bb, cb, -0.5).texture(eb, hb).normal(0.0F, 0.0F, -1.0F).next();
                bufferBuilder.vertex(ab, cb, -0.5).texture(fb, hb).normal(0.0F, 0.0F, -1.0F).next();
                bufferBuilder.vertex(ab, cb, 0.5).texture(0.75, 0.0).normal(0.0F, 0.0F, 1.0F).next();
                bufferBuilder.vertex(bb, cb, 0.5).texture(0.8125, 0.0).normal(0.0F, 0.0F, 1.0F).next();
                bufferBuilder.vertex(bb, db, 0.5).texture(0.8125, 0.0625).normal(0.0F, 0.0F, 1.0F).next();
                bufferBuilder.vertex(ab, db, 0.5).texture(0.75, 0.0625).normal(0.0F, 0.0F, 1.0F).next();
                bufferBuilder.vertex(ab, cb, -0.5).texture(0.75, 0.001953125).normal(0.0F, 1.0F, 0.0F).next();
                bufferBuilder.vertex(bb, cb, -0.5).texture(0.8125, 0.001953125).normal(0.0F, 1.0F, 0.0F).next();
                bufferBuilder.vertex(bb, cb, 0.5).texture(0.8125, 0.001953125).normal(0.0F, 1.0F, 0.0F).next();
                bufferBuilder.vertex(ab, cb, 0.5).texture(0.75, 0.001953125).normal(0.0F, 1.0F, 0.0F).next();
                bufferBuilder.vertex(ab, db, 0.5).texture(0.75, 0.001953125).normal(0.0F, -1.0F, 0.0F).next();
                bufferBuilder.vertex(bb, db, 0.5).texture(0.8125, 0.001953125).normal(0.0F, -1.0F, 0.0F).next();
                bufferBuilder.vertex(bb, db, -0.5).texture(0.8125, 0.001953125).normal(0.0F, -1.0F, 0.0F).next();
                bufferBuilder.vertex(ab, db, -0.5).texture(0.75, 0.001953125).normal(0.0F, -1.0F, 0.0F).next();
                bufferBuilder.vertex(ab, cb, 0.5).texture(0.7519531F, 0.0).normal(-1.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(ab, db, 0.5).texture(0.7519531F, 0.0625).normal(-1.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(ab, db, -0.5).texture(0.7519531F, 0.0625).normal(-1.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(ab, cb, -0.5).texture(0.7519531F, 0.0).normal(-1.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(bb, cb, -0.5).texture(0.7519531F, 0.0).normal(1.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(bb, db, -0.5).texture(0.7519531F, 0.0625).normal(1.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(bb, db, 0.5).texture(0.7519531F, 0.0625).normal(1.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(bb, cb, 0.5).texture(0.7519531F, 0.0).normal(1.0F, 0.0F, 0.0F).next();
                tessellator.draw();
            }
        }
    }

    private void method_1576(PaintingEntity paintingEntity, float f, float g) {
        int i = MathHelper.floor(paintingEntity.x);
        int j = MathHelper.floor(paintingEntity.y + g / 16.0F);
        int k = MathHelper.floor(paintingEntity.z);
        Direction direction = paintingEntity.direction;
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

        int l = this.dispatcher.world.method_8578(new BlockPos(i, j, k), 0);
        int m = l % 65536;
        int n = l / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, m, n);
        GlStateManager.color(1.0F, 1.0F, 1.0F);
    }
}


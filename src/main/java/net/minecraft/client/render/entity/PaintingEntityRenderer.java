package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.texture.PaintingManager;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.Matrix3f;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.decoration.painting.PaintingMotive;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PaintingEntityRenderer extends EntityRenderer<PaintingEntity> {
    public PaintingEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_4075(PaintingEntity paintingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        matrixStack.push();
        matrixStack.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion(180.0F - f));
        PaintingMotive paintingMotive = paintingEntity.motive;
        float h = 0.0625F;
        matrixStack.scale(0.0625F, 0.0625F, 0.0625F);
        VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayer.getEntitySolid(this.method_4077(paintingEntity)));
        PaintingManager paintingManager = MinecraftClient.getInstance().getPaintingManager();
        this.method_4074(
            matrixStack,
            vertexConsumer,
            paintingEntity,
            paintingMotive.getWidth(),
            paintingMotive.getHeight(),
            paintingManager.getPaintingSprite(paintingMotive),
            paintingManager.getBackSprite()
        );
        matrixStack.pop();
        super.render(paintingEntity, f, g, matrixStack, vertexConsumerProvider, i);
    }

    public Identifier method_4077(PaintingEntity paintingEntity) {
        return SpriteAtlasTexture.PAINTING_ATLAS_TEX;
    }

    private void method_4074(MatrixStack matrixStack, VertexConsumer vertexConsumer, PaintingEntity paintingEntity, int i, int j, Sprite sprite, Sprite sprite2) {
        MatrixStack.Entry entry = matrixStack.peek();
        Matrix4f matrix4f = entry.getModel();
        Matrix3f matrix3f = entry.getNormal();
        float f = -i / 2.0F;
        float g = -j / 2.0F;
        float h = 0.5F;
        float k = sprite2.getMinU();
        float l = sprite2.getMaxU();
        float m = sprite2.getMinV();
        float n = sprite2.getMaxV();
        float o = sprite2.getMinU();
        float p = sprite2.getMaxU();
        float q = sprite2.getMinV();
        float r = sprite2.getFrameV(1.0);
        float s = sprite2.getMinU();
        float t = sprite2.getFrameU(1.0);
        float u = sprite2.getMinV();
        float v = sprite2.getMaxV();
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
                int eb = MathHelper.floor(paintingEntity.getX());
                int fb = MathHelper.floor(paintingEntity.getY() + (cb + db) / 2.0F / 16.0F);
                int gb = MathHelper.floor(paintingEntity.getZ());
                Direction direction = paintingEntity.getHorizontalFacing();
                if (direction == Direction.NORTH) {
                    eb = MathHelper.floor(paintingEntity.getX() + (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.WEST) {
                    gb = MathHelper.floor(paintingEntity.getZ() - (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.SOUTH) {
                    eb = MathHelper.floor(paintingEntity.getX() - (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.EAST) {
                    gb = MathHelper.floor(paintingEntity.getZ() + (ab + bb) / 2.0F / 16.0F);
                }

                int hb = WorldRenderer.method_23794(paintingEntity.world, new BlockPos(eb, fb, gb));
                float ib = sprite.getFrameU(d * (w - y));
                float jb = sprite.getFrameU(d * (w - (y + 1)));
                float kb = sprite.getFrameV(e * (x - z));
                float lb = sprite.getFrameV(e * (x - (z + 1)));
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, db, jb, kb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, db, ib, kb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, cb, ib, lb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, cb, jb, lb, -0.5F, 0, 0, -1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, cb, k, m, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, cb, l, m, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, db, l, n, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, db, k, n, 0.5F, 0, 0, 1, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, cb, o, q, -0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, cb, p, q, -0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, cb, p, r, 0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, cb, o, r, 0.5F, 0, 1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, db, o, q, 0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, db, p, q, 0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, db, p, r, -0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, db, o, r, -0.5F, 0, -1, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, cb, t, u, 0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, db, t, v, 0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, db, s, v, -0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, ab, cb, s, u, -0.5F, -1, 0, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, cb, t, u, -0.5F, 1, 0, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, db, t, v, -0.5F, 1, 0, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, db, s, v, 0.5F, 1, 0, 0, hb);
                this.method_23188(matrix4f, matrix3f, vertexConsumer, bb, cb, s, u, 0.5F, 1, 0, 0, hb);
            }
        }
    }

    private void method_23188(
        Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer vertexConsumer, float f, float g, float h, float i, float j, int k, int l, int m, int n
    ) {
        vertexConsumer.vertex(matrix4f, f, g, j)
            .color(255, 255, 255, 255)
            .texture(h, i)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(n)
            .method_23763(matrix3f, k, l, m)
            .next();
    }
}


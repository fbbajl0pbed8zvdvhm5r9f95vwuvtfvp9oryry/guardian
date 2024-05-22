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
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.decoration.painting.PaintingVariant;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

@Environment(EnvType.CLIENT)
public class PaintingEntityRenderer extends EntityRenderer<PaintingEntity> {
    public PaintingEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    public void render(PaintingEntity paintingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        matrixStack.push();
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - f));
        PaintingVariant paintingVariant = paintingEntity.getVariant().value();
        VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayer.getEntitySolid(this.getTexture(paintingEntity)));
        PaintingManager paintingManager = MinecraftClient.getInstance().getPaintingManager();
        this.renderPainting(
            matrixStack,
            vertexConsumer,
            paintingEntity,
            paintingVariant.width(),
            paintingVariant.height(),
            paintingManager.getPaintingSprite(paintingVariant),
            paintingManager.getBackSprite()
        );
        matrixStack.pop();
        super.render(paintingEntity, f, g, matrixStack, vertexConsumerProvider, i);
    }

    public Identifier getTexture(PaintingEntity paintingEntity) {
        return MinecraftClient.getInstance().getPaintingManager().getBackSprite().getAtlasId();
    }

    private void renderPainting(
        MatrixStack matrices, VertexConsumer vertexConsumer, PaintingEntity entity, int width, int height, Sprite paintingSprite, Sprite backSprite
    ) {
        MatrixStack.Entry entry = matrices.peek();
        float f = -width / 2.0F;
        float g = -height / 2.0F;
        float h = 0.03125F;
        float i = backSprite.getMinU();
        float j = backSprite.getMaxU();
        float k = backSprite.getMinV();
        float l = backSprite.getMaxV();
        float m = backSprite.getMinU();
        float n = backSprite.getMaxU();
        float o = backSprite.getMinV();
        float p = backSprite.getFrameV(0.0625F);
        float q = backSprite.getMinU();
        float r = backSprite.getFrameU(0.0625F);
        float s = backSprite.getMinV();
        float t = backSprite.getMaxV();
        double d = 1.0 / width;
        double e = 1.0 / height;

        for (int u = 0; u < width; u++) {
            for (int v = 0; v < height; v++) {
                float w = f + (u + 1);
                float x = f + u;
                float y = g + (v + 1);
                float z = g + v;
                int ab = entity.getBlockX();
                int bb = MathHelper.floor(entity.getY() + (y + z) / 2.0F);
                int cb = entity.getBlockZ();
                Direction direction = entity.getHorizontalFacing();
                if (direction == Direction.NORTH) {
                    ab = MathHelper.floor(entity.getX() + (w + x) / 2.0F);
                }

                if (direction == Direction.WEST) {
                    cb = MathHelper.floor(entity.getZ() - (w + x) / 2.0F);
                }

                if (direction == Direction.SOUTH) {
                    ab = MathHelper.floor(entity.getX() - (w + x) / 2.0F);
                }

                if (direction == Direction.EAST) {
                    cb = MathHelper.floor(entity.getZ() + (w + x) / 2.0F);
                }

                int db = WorldRenderer.getLightmapCoordinates(entity.getWorld(), new BlockPos(ab, bb, cb));
                float eb = paintingSprite.getFrameU((float)(d * (width - u)));
                float fb = paintingSprite.getFrameU((float)(d * (width - (u + 1))));
                float gb = paintingSprite.getFrameV((float)(e * (height - v)));
                float hb = paintingSprite.getFrameV((float)(e * (height - (v + 1))));
                this.vertex(entry, vertexConsumer, w, z, fb, gb, -0.03125F, 0, 0, -1, db);
                this.vertex(entry, vertexConsumer, x, z, eb, gb, -0.03125F, 0, 0, -1, db);
                this.vertex(entry, vertexConsumer, x, y, eb, hb, -0.03125F, 0, 0, -1, db);
                this.vertex(entry, vertexConsumer, w, y, fb, hb, -0.03125F, 0, 0, -1, db);
                this.vertex(entry, vertexConsumer, w, y, j, k, 0.03125F, 0, 0, 1, db);
                this.vertex(entry, vertexConsumer, x, y, i, k, 0.03125F, 0, 0, 1, db);
                this.vertex(entry, vertexConsumer, x, z, i, l, 0.03125F, 0, 0, 1, db);
                this.vertex(entry, vertexConsumer, w, z, j, l, 0.03125F, 0, 0, 1, db);
                this.vertex(entry, vertexConsumer, w, y, m, o, -0.03125F, 0, 1, 0, db);
                this.vertex(entry, vertexConsumer, x, y, n, o, -0.03125F, 0, 1, 0, db);
                this.vertex(entry, vertexConsumer, x, y, n, p, 0.03125F, 0, 1, 0, db);
                this.vertex(entry, vertexConsumer, w, y, m, p, 0.03125F, 0, 1, 0, db);
                this.vertex(entry, vertexConsumer, w, z, m, o, 0.03125F, 0, -1, 0, db);
                this.vertex(entry, vertexConsumer, x, z, n, o, 0.03125F, 0, -1, 0, db);
                this.vertex(entry, vertexConsumer, x, z, n, p, -0.03125F, 0, -1, 0, db);
                this.vertex(entry, vertexConsumer, w, z, m, p, -0.03125F, 0, -1, 0, db);
                this.vertex(entry, vertexConsumer, w, y, r, s, 0.03125F, -1, 0, 0, db);
                this.vertex(entry, vertexConsumer, w, z, r, t, 0.03125F, -1, 0, 0, db);
                this.vertex(entry, vertexConsumer, w, z, q, t, -0.03125F, -1, 0, 0, db);
                this.vertex(entry, vertexConsumer, w, y, q, s, -0.03125F, -1, 0, 0, db);
                this.vertex(entry, vertexConsumer, x, y, r, s, -0.03125F, 1, 0, 0, db);
                this.vertex(entry, vertexConsumer, x, z, r, t, -0.03125F, 1, 0, 0, db);
                this.vertex(entry, vertexConsumer, x, z, q, t, 0.03125F, 1, 0, 0, db);
                this.vertex(entry, vertexConsumer, x, y, q, s, 0.03125F, 1, 0, 0, db);
            }
        }
    }

    private void vertex(
        MatrixStack.Entry matrix, VertexConsumer vertexConsumer, float x, float y, float u, float v, float z, int normalX, int normalY, int normalZ, int light
    ) {
        vertexConsumer.vertex(matrix, x, y, z)
            .color(Colors.WHITE)
            .texture(u, v)
            .overlay(OverlayTexture.DEFAULT_UV)
            .method_60803(light)
            .method_60831(matrix, normalX, normalY, normalZ);
    }
}


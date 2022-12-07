package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.PaintingTextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class PaintingRenderer extends EntityRenderer<Painting> {
    public PaintingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(Painting entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        matrixStack.pushPose();
        matrixStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        PaintingVariant paintingVariant = entity.getVariant().value();
        float f = 0.0625F;
        matrixStack.scale(0.0625F, 0.0625F, 0.0625F);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entitySolid(this.getTextureLocation(entity)));
        PaintingTextureManager paintingTextureManager = Minecraft.getInstance().getPaintingTextures();
        this.renderPainting(
            matrixStack,
            vertexConsumer,
            entity,
            paintingVariant.getWidth(),
            paintingVariant.getHeight(),
            paintingTextureManager.get(paintingVariant),
            paintingTextureManager.getBackSprite()
        );
        matrixStack.popPose();
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Painting entity) {
        return Minecraft.getInstance().getPaintingTextures().getBackSprite().atlasLocation();
    }

    private void renderPainting(
        PoseStack poseStack,
        VertexConsumer consumer,
        Painting painting,
        int i,
        int j,
        TextureAtlasSprite textureAtlasSprite,
        TextureAtlasSprite textureAtlasSprite2
    ) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        float f = -i / 2.0F;
        float g = -j / 2.0F;
        float h = 0.5F;
        float k = textureAtlasSprite2.getU0();
        float l = textureAtlasSprite2.getU1();
        float m = textureAtlasSprite2.getV0();
        float n = textureAtlasSprite2.getV1();
        float o = textureAtlasSprite2.getU0();
        float p = textureAtlasSprite2.getU1();
        float q = textureAtlasSprite2.getV0();
        float r = textureAtlasSprite2.getV(1.0);
        float s = textureAtlasSprite2.getU0();
        float t = textureAtlasSprite2.getU(1.0);
        float u = textureAtlasSprite2.getV0();
        float v = textureAtlasSprite2.getV1();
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
                int eb = painting.getBlockX();
                int fb = Mth.floor(painting.getY() + (cb + db) / 2.0F / 16.0F);
                int gb = painting.getBlockZ();
                Direction direction = painting.getDirection();
                if (direction == Direction.NORTH) {
                    eb = Mth.floor(painting.getX() + (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.WEST) {
                    gb = Mth.floor(painting.getZ() - (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.SOUTH) {
                    eb = Mth.floor(painting.getX() - (ab + bb) / 2.0F / 16.0F);
                }

                if (direction == Direction.EAST) {
                    gb = Mth.floor(painting.getZ() + (ab + bb) / 2.0F / 16.0F);
                }

                int hb = LevelRenderer.getLightColor(painting.level, new BlockPos(eb, fb, gb));
                float ib = textureAtlasSprite.getU(d * (w - y));
                float jb = textureAtlasSprite.getU(d * (w - (y + 1)));
                float kb = textureAtlasSprite.getV(e * (x - z));
                float lb = textureAtlasSprite.getV(e * (x - (z + 1)));
                this.vertex(matrix4f, matrix3f, consumer, ab, db, jb, kb, -0.5F, 0, 0, -1, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, db, ib, kb, -0.5F, 0, 0, -1, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, cb, ib, lb, -0.5F, 0, 0, -1, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, cb, jb, lb, -0.5F, 0, 0, -1, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, cb, l, m, 0.5F, 0, 0, 1, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, cb, k, m, 0.5F, 0, 0, 1, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, db, k, n, 0.5F, 0, 0, 1, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, db, l, n, 0.5F, 0, 0, 1, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, cb, o, q, -0.5F, 0, 1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, cb, p, q, -0.5F, 0, 1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, cb, p, r, 0.5F, 0, 1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, cb, o, r, 0.5F, 0, 1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, db, o, q, 0.5F, 0, -1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, db, p, q, 0.5F, 0, -1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, db, p, r, -0.5F, 0, -1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, db, o, r, -0.5F, 0, -1, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, cb, t, u, 0.5F, -1, 0, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, db, t, v, 0.5F, -1, 0, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, db, s, v, -0.5F, -1, 0, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, ab, cb, s, u, -0.5F, -1, 0, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, cb, t, u, -0.5F, 1, 0, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, db, t, v, -0.5F, 1, 0, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, db, s, v, 0.5F, 1, 0, 0, hb);
                this.vertex(matrix4f, matrix3f, consumer, bb, cb, s, u, 0.5F, 1, 0, 0, hb);
            }
        }
    }

    private void vertex(
        Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer vertexConsumer, float f, float g, float u, float v, float h, int i, int j, int k, int lightmapUV
    ) {
        vertexConsumer.vertex(matrix4f, f, g, h)
            .color(255, 255, 255, 255)
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(lightmapUV)
            .normal(matrix3f, i, j, k)
            .endVertex();
    }
}


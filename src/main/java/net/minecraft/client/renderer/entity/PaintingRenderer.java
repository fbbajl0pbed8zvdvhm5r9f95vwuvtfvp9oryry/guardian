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

    public void render(Painting entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        PaintingVariant paintingVariant = entity.getVariant().value();
        float f = 0.0625F;
        poseStack.scale(0.0625F, 0.0625F, 0.0625F);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entitySolid(this.getTextureLocation(entity)));
        PaintingTextureManager paintingTextureManager = Minecraft.getInstance().getPaintingTextures();
        this.renderPainting(
            poseStack,
            vertexConsumer,
            entity,
            paintingVariant.getWidth(),
            paintingVariant.getHeight(),
            paintingTextureManager.get(paintingVariant),
            paintingTextureManager.getBackSprite()
        );
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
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
        int width,
        int height,
        TextureAtlasSprite paintingSprite,
        TextureAtlasSprite backSprite
    ) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        float f = -width / 2.0F;
        float g = -height / 2.0F;
        float h = 0.5F;
        float i = backSprite.getU0();
        float j = backSprite.getU1();
        float k = backSprite.getV0();
        float l = backSprite.getV1();
        float m = backSprite.getU0();
        float n = backSprite.getU1();
        float o = backSprite.getV0();
        float p = backSprite.getV(0.0625F);
        float q = backSprite.getU0();
        float r = backSprite.getU(0.0625F);
        float s = backSprite.getV0();
        float t = backSprite.getV1();
        int u = width / 16;
        int v = height / 16;
        double d = 1.0 / u;
        double e = 1.0 / v;

        for (int w = 0; w < u; w++) {
            for (int x = 0; x < v; x++) {
                float y = f + (w + 1) * 16;
                float z = f + w * 16;
                float ab = g + (x + 1) * 16;
                float bb = g + x * 16;
                int cb = painting.getBlockX();
                int db = Mth.floor(painting.getY() + (ab + bb) / 2.0F / 16.0F);
                int eb = painting.getBlockZ();
                Direction direction = painting.getDirection();
                if (direction == Direction.NORTH) {
                    cb = Mth.floor(painting.getX() + (y + z) / 2.0F / 16.0F);
                }

                if (direction == Direction.WEST) {
                    eb = Mth.floor(painting.getZ() - (y + z) / 2.0F / 16.0F);
                }

                if (direction == Direction.SOUTH) {
                    cb = Mth.floor(painting.getX() - (y + z) / 2.0F / 16.0F);
                }

                if (direction == Direction.EAST) {
                    eb = Mth.floor(painting.getZ() + (y + z) / 2.0F / 16.0F);
                }

                int fb = LevelRenderer.getLightColor(painting.level(), new BlockPos(cb, db, eb));
                float gb = paintingSprite.getU((float)(d * (u - w)));
                float hb = paintingSprite.getU((float)(d * (u - (w + 1))));
                float ib = paintingSprite.getV((float)(e * (v - x)));
                float jb = paintingSprite.getV((float)(e * (v - (x + 1))));
                this.vertex(matrix4f, matrix3f, consumer, y, bb, hb, ib, -0.5F, 0, 0, -1, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, bb, gb, ib, -0.5F, 0, 0, -1, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, ab, gb, jb, -0.5F, 0, 0, -1, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, ab, hb, jb, -0.5F, 0, 0, -1, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, ab, j, k, 0.5F, 0, 0, 1, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, ab, i, k, 0.5F, 0, 0, 1, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, bb, i, l, 0.5F, 0, 0, 1, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, bb, j, l, 0.5F, 0, 0, 1, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, ab, m, o, -0.5F, 0, 1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, ab, n, o, -0.5F, 0, 1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, ab, n, p, 0.5F, 0, 1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, ab, m, p, 0.5F, 0, 1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, bb, m, o, 0.5F, 0, -1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, bb, n, o, 0.5F, 0, -1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, bb, n, p, -0.5F, 0, -1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, bb, m, p, -0.5F, 0, -1, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, ab, r, s, 0.5F, -1, 0, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, bb, r, t, 0.5F, -1, 0, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, bb, q, t, -0.5F, -1, 0, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, y, ab, q, s, -0.5F, -1, 0, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, ab, r, s, -0.5F, 1, 0, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, bb, r, t, -0.5F, 1, 0, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, bb, q, t, 0.5F, 1, 0, 0, fb);
                this.vertex(matrix4f, matrix3f, consumer, z, ab, q, s, 0.5F, 1, 0, 0, fb);
            }
        }
    }

    private void vertex(
        Matrix4f pose,
        Matrix3f normal,
        VertexConsumer consumer,
        float x,
        float y,
        float u,
        float v,
        float z,
        int normalX,
        int normalY,
        int normalZ,
        int lightmapUV
    ) {
        consumer.vertex(pose, x, y, z)
            .color(255, 255, 255, 255)
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(lightmapUV)
            .normal(normal, normalX, normalY, normalZ)
            .endVertex();
    }
}


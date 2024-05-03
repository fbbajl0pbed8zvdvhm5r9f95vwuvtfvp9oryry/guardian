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

@Environment(EnvType.CLIENT)
public class PaintingRenderer extends EntityRenderer<Painting> {
    public PaintingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public void render(Painting painting, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - f));
        PaintingVariant paintingVariant = painting.getVariant().value();
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entitySolid(this.getTextureLocation(painting)));
        PaintingTextureManager paintingTextureManager = Minecraft.getInstance().getPaintingTextures();
        this.renderPainting(
            poseStack,
            vertexConsumer,
            painting,
            paintingVariant.width(),
            paintingVariant.height(),
            paintingTextureManager.get(paintingVariant),
            paintingTextureManager.getBackSprite()
        );
        poseStack.popPose();
        super.render(painting, f, g, poseStack, multiBufferSource, i);
    }

    public ResourceLocation getTextureLocation(Painting painting) {
        return Minecraft.getInstance().getPaintingTextures().getBackSprite().atlasLocation();
    }

    private void renderPainting(
        PoseStack poseStack,
        VertexConsumer vertexConsumer,
        Painting painting,
        int i,
        int j,
        TextureAtlasSprite textureAtlasSprite,
        TextureAtlasSprite textureAtlasSprite2
    ) {
        PoseStack.Pose pose = poseStack.last();
        float f = -i / 2.0F;
        float g = -j / 2.0F;
        float h = 0.03125F;
        float k = textureAtlasSprite2.getU0();
        float l = textureAtlasSprite2.getU1();
        float m = textureAtlasSprite2.getV0();
        float n = textureAtlasSprite2.getV1();
        float o = textureAtlasSprite2.getU0();
        float p = textureAtlasSprite2.getU1();
        float q = textureAtlasSprite2.getV0();
        float r = textureAtlasSprite2.getV(0.0625F);
        float s = textureAtlasSprite2.getU0();
        float t = textureAtlasSprite2.getU(0.0625F);
        float u = textureAtlasSprite2.getV0();
        float v = textureAtlasSprite2.getV1();
        double d = 1.0 / i;
        double e = 1.0 / j;

        for (int w = 0; w < i; w++) {
            for (int x = 0; x < j; x++) {
                float y = f + (w + 1);
                float z = f + w;
                float ab = g + (x + 1);
                float bb = g + x;
                int cb = painting.getBlockX();
                int db = Mth.floor(painting.getY() + (ab + bb) / 2.0F);
                int eb = painting.getBlockZ();
                Direction direction = painting.getDirection();
                if (direction == Direction.NORTH) {
                    cb = Mth.floor(painting.getX() + (y + z) / 2.0F);
                }

                if (direction == Direction.WEST) {
                    eb = Mth.floor(painting.getZ() - (y + z) / 2.0F);
                }

                if (direction == Direction.SOUTH) {
                    cb = Mth.floor(painting.getX() - (y + z) / 2.0F);
                }

                if (direction == Direction.EAST) {
                    eb = Mth.floor(painting.getZ() + (y + z) / 2.0F);
                }

                int fb = LevelRenderer.getLightColor(painting.level(), new BlockPos(cb, db, eb));
                float gb = textureAtlasSprite.getU((float)(d * (i - w)));
                float hb = textureAtlasSprite.getU((float)(d * (i - (w + 1))));
                float ib = textureAtlasSprite.getV((float)(e * (j - x)));
                float jb = textureAtlasSprite.getV((float)(e * (j - (x + 1))));
                this.vertex(pose, vertexConsumer, y, bb, hb, ib, -0.03125F, 0, 0, -1, fb);
                this.vertex(pose, vertexConsumer, z, bb, gb, ib, -0.03125F, 0, 0, -1, fb);
                this.vertex(pose, vertexConsumer, z, ab, gb, jb, -0.03125F, 0, 0, -1, fb);
                this.vertex(pose, vertexConsumer, y, ab, hb, jb, -0.03125F, 0, 0, -1, fb);
                this.vertex(pose, vertexConsumer, y, ab, l, m, 0.03125F, 0, 0, 1, fb);
                this.vertex(pose, vertexConsumer, z, ab, k, m, 0.03125F, 0, 0, 1, fb);
                this.vertex(pose, vertexConsumer, z, bb, k, n, 0.03125F, 0, 0, 1, fb);
                this.vertex(pose, vertexConsumer, y, bb, l, n, 0.03125F, 0, 0, 1, fb);
                this.vertex(pose, vertexConsumer, y, ab, o, q, -0.03125F, 0, 1, 0, fb);
                this.vertex(pose, vertexConsumer, z, ab, p, q, -0.03125F, 0, 1, 0, fb);
                this.vertex(pose, vertexConsumer, z, ab, p, r, 0.03125F, 0, 1, 0, fb);
                this.vertex(pose, vertexConsumer, y, ab, o, r, 0.03125F, 0, 1, 0, fb);
                this.vertex(pose, vertexConsumer, y, bb, o, q, 0.03125F, 0, -1, 0, fb);
                this.vertex(pose, vertexConsumer, z, bb, p, q, 0.03125F, 0, -1, 0, fb);
                this.vertex(pose, vertexConsumer, z, bb, p, r, -0.03125F, 0, -1, 0, fb);
                this.vertex(pose, vertexConsumer, y, bb, o, r, -0.03125F, 0, -1, 0, fb);
                this.vertex(pose, vertexConsumer, y, ab, t, u, 0.03125F, -1, 0, 0, fb);
                this.vertex(pose, vertexConsumer, y, bb, t, v, 0.03125F, -1, 0, 0, fb);
                this.vertex(pose, vertexConsumer, y, bb, s, v, -0.03125F, -1, 0, 0, fb);
                this.vertex(pose, vertexConsumer, y, ab, s, u, -0.03125F, -1, 0, 0, fb);
                this.vertex(pose, vertexConsumer, z, ab, t, u, -0.03125F, 1, 0, 0, fb);
                this.vertex(pose, vertexConsumer, z, bb, t, v, -0.03125F, 1, 0, 0, fb);
                this.vertex(pose, vertexConsumer, z, bb, s, v, 0.03125F, 1, 0, 0, fb);
                this.vertex(pose, vertexConsumer, z, ab, s, u, 0.03125F, 1, 0, 0, fb);
            }
        }
    }

    private void vertex(PoseStack.Pose pose, VertexConsumer vertexConsumer, float f, float g, float h, float i, float j, int k, int l, int m, int n) {
        vertexConsumer.vertex(pose, f, g, j)
            .color(255, 255, 255, 255)
            .uv(h, i)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(n)
            .normal(pose, k, l, m)
            .endVertex();
    }
}


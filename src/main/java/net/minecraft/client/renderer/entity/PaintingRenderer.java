package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.PaintingRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.Level;

@Environment(EnvType.CLIENT)
public class PaintingRenderer extends EntityRenderer<Painting, PaintingRenderState> {
    private static final ResourceLocation BACK_SPRITE_LOCATION = ResourceLocation.withDefaultNamespace("back");
    private final TextureAtlas paintingsAtlas;

    public PaintingRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.paintingsAtlas = context.getAtlas(AtlasIds.PAINTINGS);
    }

    public void submit(
        PaintingRenderState paintingRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState
    ) {
        PaintingVariant paintingVariant = paintingRenderState.variant;
        if (paintingVariant != null) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180 - paintingRenderState.direction.get2DDataValue() * 90));
            TextureAtlasSprite textureAtlasSprite = this.paintingsAtlas.getSprite(paintingVariant.assetId());
            TextureAtlasSprite textureAtlasSprite2 = this.paintingsAtlas.getSprite(BACK_SPRITE_LOCATION);
            this.renderPainting(
                poseStack,
                submitNodeCollector,
                RenderType.entitySolidZOffsetForward(textureAtlasSprite2.atlasLocation()),
                paintingRenderState.lightCoordsPerBlock,
                paintingVariant.width(),
                paintingVariant.height(),
                textureAtlasSprite,
                textureAtlasSprite2
            );
            poseStack.popPose();
            super.submit(paintingRenderState, poseStack, submitNodeCollector, cameraRenderState);
        }
    }

    public PaintingRenderState createRenderState() {
        return new PaintingRenderState();
    }

    public void extractRenderState(Painting painting, PaintingRenderState paintingRenderState, float f) {
        super.extractRenderState(painting, paintingRenderState, f);
        Direction direction = painting.getDirection();
        PaintingVariant paintingVariant = painting.getVariant().value();
        paintingRenderState.direction = direction;
        paintingRenderState.variant = paintingVariant;
        int i = paintingVariant.width();
        int j = paintingVariant.height();
        if (paintingRenderState.lightCoordsPerBlock.length != i * j) {
            paintingRenderState.lightCoordsPerBlock = new int[i * j];
        }

        float g = -i / 2.0F;
        float h = -j / 2.0F;
        Level level = painting.level();

        for (int k = 0; k < j; k++) {
            for (int l = 0; l < i; l++) {
                float m = l + g + 0.5F;
                float n = k + h + 0.5F;
                int o = painting.getBlockX();
                int p = Mth.floor(painting.getY() + n);
                int q = painting.getBlockZ();
                switch (direction) {
                    case NORTH:
                        o = Mth.floor(painting.getX() + m);
                        break;
                    case WEST:
                        q = Mth.floor(painting.getZ() - m);
                        break;
                    case SOUTH:
                        o = Mth.floor(painting.getX() - m);
                        break;
                    case EAST:
                        q = Mth.floor(painting.getZ() + m);
                }

                paintingRenderState.lightCoordsPerBlock[l + k * i] = LevelRenderer.getLightColor(level, new BlockPos(o, p, q));
            }
        }
    }

    private void renderPainting(
        PoseStack poseStack,
        SubmitNodeCollector nodeCollector,
        RenderType renderType,
        int[] packedLightPerBlock,
        int width,
        int height,
        TextureAtlasSprite frontSprite,
        TextureAtlasSprite backSprite
    ) {
        nodeCollector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
            float f = -width / 2.0F;
            float g = -height / 2.0F;
            float h = 0.03125F;
            float k = backSprite.getU0();
            float l = backSprite.getU1();
            float m = backSprite.getV0();
            float n = backSprite.getV1();
            float o = backSprite.getU0();
            float p = backSprite.getU1();
            float q = backSprite.getV0();
            float r = backSprite.getV(0.0625F);
            float s = backSprite.getU0();
            float t = backSprite.getU(0.0625F);
            float u = backSprite.getV0();
            float v = backSprite.getV1();
            double d = 1.0 / width;
            double e = 1.0 / height;

            for (int w = 0; w < width; w++) {
                for (int x = 0; x < height; x++) {
                    float y = f + (w + 1);
                    float z = f + w;
                    float ab = g + (x + 1);
                    float bb = g + x;
                    int cb = packedLightPerBlock[w + x * width];
                    float db = frontSprite.getU((float)(d * (width - w)));
                    float eb = frontSprite.getU((float)(d * (width - (w + 1))));
                    float fb = frontSprite.getV((float)(e * (height - x)));
                    float gb = frontSprite.getV((float)(e * (height - (x + 1))));
                    this.vertex(pose, vertexConsumer, y, bb, eb, fb, -0.03125F, 0, 0, -1, cb);
                    this.vertex(pose, vertexConsumer, z, bb, db, fb, -0.03125F, 0, 0, -1, cb);
                    this.vertex(pose, vertexConsumer, z, ab, db, gb, -0.03125F, 0, 0, -1, cb);
                    this.vertex(pose, vertexConsumer, y, ab, eb, gb, -0.03125F, 0, 0, -1, cb);
                    this.vertex(pose, vertexConsumer, y, ab, l, m, 0.03125F, 0, 0, 1, cb);
                    this.vertex(pose, vertexConsumer, z, ab, k, m, 0.03125F, 0, 0, 1, cb);
                    this.vertex(pose, vertexConsumer, z, bb, k, n, 0.03125F, 0, 0, 1, cb);
                    this.vertex(pose, vertexConsumer, y, bb, l, n, 0.03125F, 0, 0, 1, cb);
                    this.vertex(pose, vertexConsumer, y, ab, o, q, -0.03125F, 0, 1, 0, cb);
                    this.vertex(pose, vertexConsumer, z, ab, p, q, -0.03125F, 0, 1, 0, cb);
                    this.vertex(pose, vertexConsumer, z, ab, p, r, 0.03125F, 0, 1, 0, cb);
                    this.vertex(pose, vertexConsumer, y, ab, o, r, 0.03125F, 0, 1, 0, cb);
                    this.vertex(pose, vertexConsumer, y, bb, o, q, 0.03125F, 0, -1, 0, cb);
                    this.vertex(pose, vertexConsumer, z, bb, p, q, 0.03125F, 0, -1, 0, cb);
                    this.vertex(pose, vertexConsumer, z, bb, p, r, -0.03125F, 0, -1, 0, cb);
                    this.vertex(pose, vertexConsumer, y, bb, o, r, -0.03125F, 0, -1, 0, cb);
                    this.vertex(pose, vertexConsumer, y, ab, t, u, 0.03125F, -1, 0, 0, cb);
                    this.vertex(pose, vertexConsumer, y, bb, t, v, 0.03125F, -1, 0, 0, cb);
                    this.vertex(pose, vertexConsumer, y, bb, s, v, -0.03125F, -1, 0, 0, cb);
                    this.vertex(pose, vertexConsumer, y, ab, s, u, -0.03125F, -1, 0, 0, cb);
                    this.vertex(pose, vertexConsumer, z, ab, t, u, -0.03125F, 1, 0, 0, cb);
                    this.vertex(pose, vertexConsumer, z, bb, t, v, -0.03125F, 1, 0, 0, cb);
                    this.vertex(pose, vertexConsumer, z, bb, s, v, 0.03125F, 1, 0, 0, cb);
                    this.vertex(pose, vertexConsumer, z, ab, s, u, 0.03125F, 1, 0, 0, cb);
                }
            }
        });
    }

    private void vertex(
        PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float u, float v, float z, int normalX, int normalY, int normalZ, int packedLight
    ) {
        consumer.addVertex(pose, x, y, z)
            .setColor(-1)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(packedLight)
            .setNormal(pose, normalX, normalY, normalZ);
    }
}


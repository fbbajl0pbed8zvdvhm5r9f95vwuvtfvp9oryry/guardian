package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Display;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public abstract class DisplayRenderer<T extends Display> extends EntityRenderer<T> {
    private static final float MAX_SHADOW_RADIUS = 64.0F;
    private final EntityRenderDispatcher entityRenderDispatcher;

    protected DisplayRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.entityRenderDispatcher = context.getEntityRenderDispatcher();
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(T entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float f = entity.calculateInterpolationProgress(partialTick);
        this.shadowRadius = Math.min(entity.getShadowRadius(f), 64.0F);
        this.shadowStrength = entity.getShadowStrength(f);
        int i = entity.getPackedBrightnessOverride();
        int j = i != -1 ? i : packedLight;
        super.render(entity, entityYaw, partialTick, poseStack, buffer, j);
        poseStack.pushPose();
        poseStack.mulPose(this.calculateOrientation(entity));
        Transformation transformation = entity.transformation(f);
        poseStack.mulPoseMatrix(transformation.getMatrix());
        poseStack.last().normal().rotate(transformation.getLeftRotation()).rotate(transformation.getRightRotation());
        this.renderInner(entity, poseStack, buffer, j, f);
        poseStack.popPose();
    }

    private Quaternionf calculateOrientation(T display) {
        Camera camera = this.entityRenderDispatcher.camera;

        return switch (display.getBillboardConstraints()) {
            case FIXED -> display.orientation();
            case HORIZONTAL -> new Quaternionf()
                .rotationYXZ((float) (-Math.PI / 180.0) * display.getYRot(), (float) (-Math.PI / 180.0) * camera.getXRot(), 0.0F);
            case VERTICAL -> new Quaternionf()
                .rotationYXZ((float) Math.PI - (float) (Math.PI / 180.0) * camera.getYRot(), (float) (Math.PI / 180.0) * display.getXRot(), 0.0F);
            case CENTER -> new Quaternionf()
                .rotationYXZ((float) Math.PI - (float) (Math.PI / 180.0) * camera.getYRot(), (float) (-Math.PI / 180.0) * camera.getXRot(), 0.0F);
        };
    }

    protected abstract void renderInner(T textDisplay, PoseStack poseStack, MultiBufferSource buffer, int lightmapUV, float partialTick);

    @Environment(EnvType.CLIENT)
    public static class BlockDisplayRenderer extends DisplayRenderer<Display.BlockDisplay> {
        private final BlockRenderDispatcher blockRenderer;

        protected BlockDisplayRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.blockRenderer = context.getBlockRenderDispatcher();
        }

        public void renderInner(Display.BlockDisplay blockDisplay, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, float f) {
            this.blockRenderer.renderSingleBlock(blockDisplay.getBlockState(), poseStack, multiBufferSource, i, OverlayTexture.NO_OVERLAY);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ItemDisplayRenderer extends DisplayRenderer<Display.ItemDisplay> {
        private final ItemRenderer itemRenderer;

        protected ItemDisplayRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.itemRenderer = context.getItemRenderer();
        }

        public void renderInner(Display.ItemDisplay itemDisplay, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, float f) {
            this.itemRenderer
                .renderStatic(
                    itemDisplay.getItemStack(),
                    itemDisplay.getItemTransform(),
                    i,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    multiBufferSource,
                    itemDisplay.getLevel(),
                    itemDisplay.getId()
                );
        }
    }

    @Environment(EnvType.CLIENT)
    public static class TextDisplayRenderer extends DisplayRenderer<Display.TextDisplay> {
        private final Font font;

        protected TextDisplayRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.font = context.getFont();
        }

        private Display.TextDisplay.CachedInfo splitLines(Component text, int maxWidth) {
            List<FormattedCharSequence> list = this.font.split(text, maxWidth);
            List<Display.TextDisplay.CachedLine> list2 = new ArrayList<>(list.size());
            int i = 0;

            for (FormattedCharSequence formattedCharSequence : list) {
                int j = this.font.width(formattedCharSequence);
                i = Math.max(i, j);
                list2.add(new Display.TextDisplay.CachedLine(formattedCharSequence, j));
            }

            return new Display.TextDisplay.CachedInfo(list2, i);
        }

        public void renderInner(Display.TextDisplay textDisplay, PoseStack poseStack, MultiBufferSource buffer, int lightmapUV, float partialTick) {
            byte b = textDisplay.getFlags();
            boolean bl = (b & 2) != 0;
            boolean bl2 = (b & 4) != 0;
            boolean bl3 = (b & 1) != 0;
            Display.TextDisplay.Align align = Display.TextDisplay.getAlign(b);
            byte c = textDisplay.getTextOpacity(partialTick);
            int i;
            if (bl2) {
                float f = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
                i = (int)(f * 255.0F) << 24;
            } else {
                i = textDisplay.getBackgroundColor(partialTick);
            }

            float g = 0.0F;
            Matrix4f matrix4f = poseStack.last().pose();
            matrix4f.rotate((float) Math.PI, 0.0F, 1.0F, 0.0F);
            matrix4f.scale(-0.025F, -0.025F, -0.025F);
            Display.TextDisplay.CachedInfo cachedInfo = textDisplay.cacheDisplay(this::splitLines);
            int k = 9 + 1;
            int l = cachedInfo.width();
            int m = cachedInfo.lines().size() * k;
            matrix4f.translate(1.0F - l / 2.0F, -m, 0.0F);
            if (i != 0) {
                VertexConsumer vertexConsumer = buffer.getBuffer(bl ? RenderType.textBackgroundSeeThrough() : RenderType.textBackground());
                vertexConsumer.vertex(matrix4f, -1.0F, -1.0F, 0.0F).color(i).uv2(lightmapUV).endVertex();
                vertexConsumer.vertex(matrix4f, -1.0F, m, 0.0F).color(i).uv2(lightmapUV).endVertex();
                vertexConsumer.vertex(matrix4f, l, m, 0.0F).color(i).uv2(lightmapUV).endVertex();
                vertexConsumer.vertex(matrix4f, l, -1.0F, 0.0F).color(i).uv2(lightmapUV).endVertex();
            }

            for (Display.TextDisplay.CachedLine cachedLine : cachedInfo.lines()) {
                float h = switch (align) {
                    case LEFT -> 0.0F;
                    case RIGHT -> l - cachedLine.width();
                    case CENTER -> l / 2.0F - cachedLine.width() / 2.0F;
                };
                this.font
                    .drawInBatch(
                        cachedLine.contents(),
                        h,
                        g,
                        c << 24 | 16777215,
                        bl3,
                        matrix4f,
                        buffer,
                        bl ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET,
                        0,
                        lightmapUV
                    );
                g += k;
            }
        }
    }
}


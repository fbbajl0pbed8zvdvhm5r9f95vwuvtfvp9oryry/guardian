package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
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
import org.joml.Quaternionfc;

@Environment(EnvType.CLIENT)
public abstract class DisplayRenderer<T extends Display> extends EntityRenderer<T> {
    private static final float MAX_SHADOW_RADIUS = 64.0F;
    private final EntityRenderDispatcher entityRenderDispatcher;

    protected DisplayRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.entityRenderDispatcher = context.getEntityRenderDispatcher();
    }

    public ResourceLocation getTextureLocation(T display) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    public void render(T display, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        float h = display.calculateInterpolationProgress(g);
        this.shadowRadius = Math.min(display.getShadowRadius(h), 64.0F);
        this.shadowStrength = display.getShadowStrength(h);
        int j = display.getPackedBrightnessOverride();
        int k = j != -1 ? j : i;
        super.render(display, f, g, poseStack, multiBufferSource, k);
        poseStack.pushPose();
        poseStack.mulPose(this.calculateOrientation(display));
        Transformation transformation = display.transformation(h);
        poseStack.mulPoseMatrix(transformation.getMatrix());
        poseStack.last().normal().rotate((Quaternionfc)transformation.getLeftRotation()).rotate((Quaternionfc)transformation.getRightRotation());
        this.renderInner(display, poseStack, multiBufferSource, k, h);
        poseStack.popPose();
    }

    private Quaternionf calculateOrientation(T display) {
        Camera camera = this.entityRenderDispatcher.camera;
        Quaternionf var10000;
        switch (display.getBillboardConstraints()) {
            case FIXED:
                var10000 = display.orientation();
                break;
            case HORIZONTAL:
                var10000 = (new Quaternionf()).rotationYXZ(-0.017453292F * display.getYRot(), -0.017453292F * camera.getXRot(), 0.0F);
                break;
            case VERTICAL:
                var10000 = (new Quaternionf()).rotationYXZ(3.1415927F - 0.017453292F * camera.getYRot(), 0.017453292F * display.getXRot(), 0.0F);
                break;
            case CENTER:
                var10000 = (new Quaternionf()).rotationYXZ(3.1415927F - 0.017453292F * camera.getYRot(), -0.017453292F * camera.getXRot(), 0.0F);
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    protected abstract void renderInner(T var1, PoseStack var2, MultiBufferSource var3, int var4, float var5);

    @Environment(EnvType.CLIENT)
    public static class TextDisplayRenderer extends DisplayRenderer<Display.TextDisplay> {
        private final Font font;

        protected TextDisplayRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.font = context.getFont();
        }

        private Display.TextDisplay.CachedInfo splitLines(Component component, int i) {
            List<FormattedCharSequence> list = this.font.split(component, i);
            List<Display.TextDisplay.CachedLine> list2 = new ArrayList(list.size());
            int j = 0;
            Iterator var6 = list.iterator();

            while(var6.hasNext()) {
                FormattedCharSequence formattedCharSequence = (FormattedCharSequence)var6.next();
                int k = this.font.width(formattedCharSequence);
                j = Math.max(j, k);
                list2.add(new Display.TextDisplay.CachedLine(formattedCharSequence, k));
            }

            return new Display.TextDisplay.CachedInfo(list2, j);
        }

        public void renderInner(Display.TextDisplay textDisplay, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, float f) {
            byte b = textDisplay.getFlags();
            boolean bl = (b & 2) != 0;
            boolean bl2 = (b & 4) != 0;
            boolean bl3 = (b & 1) != 0;
            Display.TextDisplay.Align align = Display.TextDisplay.getAlign(b);
            byte c = textDisplay.getTextOpacity(f);
            int k;
            float h;
            if (bl2) {
                h = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
                k = (int)(h * 255.0F) << 24;
            } else {
                k = textDisplay.getBackgroundColor(f);
            }

            h = 0.0F;
            Matrix4f matrix4f = poseStack.last().pose();
            matrix4f.rotate(3.1415927F, 0.0F, 1.0F, 0.0F);
            matrix4f.scale(-0.025F, -0.025F, -0.025F);
            Display.TextDisplay.CachedInfo cachedInfo = textDisplay.cacheDisplay(this::splitLines);
            Objects.requireNonNull(this.font);
            int l = 9 + 1;
            int m = cachedInfo.width();
            int n = cachedInfo.lines().size() * l;
            matrix4f.translate(1.0F - (float)m / 2.0F, (float)(-n), 0.0F);
            if (k != 0) {
                VertexConsumer vertexConsumer = multiBufferSource.getBuffer(bl ? RenderType.textBackgroundSeeThrough() : RenderType.textBackground());
                vertexConsumer.vertex(matrix4f, -1.0F, -1.0F, 0.0F).color(k).uv2(i).endVertex();
                vertexConsumer.vertex(matrix4f, -1.0F, (float)n, 0.0F).color(k).uv2(i).endVertex();
                vertexConsumer.vertex(matrix4f, (float)m, (float)n, 0.0F).color(k).uv2(i).endVertex();
                vertexConsumer.vertex(matrix4f, (float)m, -1.0F, 0.0F).color(k).uv2(i).endVertex();
            }

            for(Iterator var22 = cachedInfo.lines().iterator(); var22.hasNext(); h += (float)l) {
                Display.TextDisplay.CachedLine cachedLine = (Display.TextDisplay.CachedLine)var22.next();
                float var10000;
                switch (align) {
                    case LEFT:
                        var10000 = 0.0F;
                        break;
                    case RIGHT:
                        var10000 = (float)(m - cachedLine.width());
                        break;
                    case CENTER:
                        var10000 = (float)m / 2.0F - (float)cachedLine.width() / 2.0F;
                        break;
                    default:
                        throw new IncompatibleClassChangeError();
                }

                float o = var10000;
                this.font.drawInBatch((FormattedCharSequence)cachedLine.contents(), o, h, c << 24 | 16777215, bl3, matrix4f, multiBufferSource, bl ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET, 0, i);
            }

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
            this.itemRenderer.renderStatic(itemDisplay.getItemStack(), itemDisplay.getItemTransform(), i, OverlayTexture.NO_OVERLAY, poseStack, multiBufferSource, itemDisplay.getLevel(), itemDisplay.getId());
        }
    }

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
}


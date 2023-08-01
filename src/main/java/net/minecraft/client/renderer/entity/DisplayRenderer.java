package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

@Environment(EnvType.CLIENT)
public abstract class DisplayRenderer<T extends Display, S> extends EntityRenderer<T> {
    private final EntityRenderDispatcher entityRenderDispatcher;

    protected DisplayRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.entityRenderDispatcher = context.getEntityRenderDispatcher();
    }

    public ResourceLocation getTextureLocation(T display) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    public void render(T display, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        Display.RenderState renderState = display.renderState();
        if (renderState != null) {
            S object = this.getSubState(display);
            if (object != null) {
                float h = display.calculateInterpolationProgress(g);
                this.shadowRadius = renderState.shadowRadius().get(h);
                this.shadowStrength = renderState.shadowStrength().get(h);
                int j = renderState.brightnessOverride();
                int k = j != -1 ? j : i;
                super.render(display, f, g, poseStack, multiBufferSource, k);
                poseStack.pushPose();
                poseStack.mulPose(this.calculateOrientation(renderState, display, g, new Quaternionf()));
                Transformation transformation = (Transformation)renderState.transformation().get(h);
                poseStack.mulPoseMatrix(transformation.getMatrix());
                poseStack.last().normal().rotate((Quaternionfc)transformation.getLeftRotation()).rotate((Quaternionfc)transformation.getRightRotation());
                this.renderInner(display, object, poseStack, multiBufferSource, k, h);
                poseStack.popPose();
            }
        }
    }

    private Quaternionf calculateOrientation(Display.RenderState renderState, T display, float f, Quaternionf quaternionf) {
        Camera camera = this.entityRenderDispatcher.camera;
        Quaternionf var10000;
        switch (renderState.billboardConstraints()) {
            case FIXED:
                var10000 = quaternionf.rotationYXZ(-0.017453292F * entityYRot(display, f), 0.017453292F * entityXRot(display, f), 0.0F);
                break;
            case HORIZONTAL:
                var10000 = quaternionf.rotationYXZ(-0.017453292F * entityYRot(display, f), 0.017453292F * cameraXRot(camera), 0.0F);
                break;
            case VERTICAL:
                var10000 = quaternionf.rotationYXZ(-0.017453292F * cameraYrot(camera), 0.017453292F * entityXRot(display, f), 0.0F);
                break;
            case CENTER:
                var10000 = quaternionf.rotationYXZ(-0.017453292F * cameraYrot(camera), 0.017453292F * cameraXRot(camera), 0.0F);
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        return var10000;
    }

    private static float cameraYrot(Camera camera) {
        return camera.getYRot() - 180.0F;
    }

    private static float cameraXRot(Camera camera) {
        return -camera.getXRot();
    }

    private static <T extends Display> float entityYRot(T display, float f) {
        return Mth.rotLerp(f, display.yRotO, display.getYRot());
    }

    private static <T extends Display> float entityXRot(T display, float f) {
        return Mth.lerp(f, display.xRotO, display.getXRot());
    }

    @Nullable
    protected abstract S getSubState(T var1);

    protected abstract void renderInner(T var1, S var2, PoseStack var3, MultiBufferSource var4, int var5, float var6);

    @Environment(EnvType.CLIENT)
    public static class TextDisplayRenderer extends DisplayRenderer<Display.TextDisplay, Display.TextDisplay.TextRenderState> {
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

        @Nullable
        protected Display.TextDisplay.TextRenderState getSubState(Display.TextDisplay textDisplay) {
            return textDisplay.textRenderState();
        }

        public void renderInner(Display.TextDisplay textDisplay, Display.TextDisplay.TextRenderState textRenderState, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, float f) {
            byte b = textRenderState.flags();
            boolean bl = (b & 2) != 0;
            boolean bl2 = (b & 4) != 0;
            boolean bl3 = (b & 1) != 0;
            Display.TextDisplay.Align align = Display.TextDisplay.getAlign(b);
            byte c = (byte)textRenderState.textOpacity().get(f);
            int k;
            float h;
            if (bl2) {
                h = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
                k = (int)(h * 255.0F) << 24;
            } else {
                k = textRenderState.backgroundColor().get(f);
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

            for(Iterator var23 = cachedInfo.lines().iterator(); var23.hasNext(); h += (float)l) {
                Display.TextDisplay.CachedLine cachedLine = (Display.TextDisplay.CachedLine)var23.next();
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
    public static class ItemDisplayRenderer extends DisplayRenderer<Display.ItemDisplay, Display.ItemDisplay.ItemRenderState> {
        private final ItemRenderer itemRenderer;

        protected ItemDisplayRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.itemRenderer = context.getItemRenderer();
        }

        @Nullable
        protected Display.ItemDisplay.ItemRenderState getSubState(Display.ItemDisplay itemDisplay) {
            return itemDisplay.itemRenderState();
        }

        public void renderInner(Display.ItemDisplay itemDisplay, Display.ItemDisplay.ItemRenderState itemRenderState, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, float f) {
            poseStack.mulPose(Axis.YP.rotation(3.1415927F));
            this.itemRenderer.renderStatic(itemRenderState.itemStack(), itemRenderState.itemTransform(), i, OverlayTexture.NO_OVERLAY, poseStack, multiBufferSource, itemDisplay.level(), itemDisplay.getId());
        }
    }

    @Environment(EnvType.CLIENT)
    public static class BlockDisplayRenderer extends DisplayRenderer<Display.BlockDisplay, Display.BlockDisplay.BlockRenderState> {
        private final BlockRenderDispatcher blockRenderer;

        protected BlockDisplayRenderer(EntityRendererProvider.Context context) {
            super(context);
            this.blockRenderer = context.getBlockRenderDispatcher();
        }

        @Nullable
        protected Display.BlockDisplay.BlockRenderState getSubState(Display.BlockDisplay blockDisplay) {
            return blockDisplay.blockRenderState();
        }

        public void renderInner(Display.BlockDisplay blockDisplay, Display.BlockDisplay.BlockRenderState blockRenderState, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, float f) {
            this.blockRenderer.renderSingleBlock(blockRenderState.blockState(), poseStack, multiBufferSource, i, OverlayTexture.NO_OVERLAY);
        }
    }
}


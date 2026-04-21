package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class NameTagFeatureRenderer {
    public void renderTranslucent(final SubmitNodeCollection nodeCollection, final FeatureFrameContext context) {
        NameTagFeatureRenderer.GlyphRenderer glyphRenderer = new NameTagFeatureRenderer.GlyphRenderer(context.bufferSource());
        NameTagFeatureRenderer.Storage storage = nodeCollection.getNameTagSubmits();
        storage.nameTagSubmitsSeethrough.sort(Comparator.comparing(NameTagFeatureRenderer.Submit::distanceToCameraSq).reversed());

        for (NameTagFeatureRenderer.Submit nameTag : storage.nameTagSubmitsSeethrough) {
            Font.PreparedText preparedText = prepareText(context.font(), nameTag);
            glyphRenderer.prepare(nameTag, Font.DisplayMode.SEE_THROUGH);
            preparedText.visit(glyphRenderer);
        }

        for (NameTagFeatureRenderer.Submit nameTag : storage.nameTagSubmitsNormal) {
            Font.PreparedText preparedText = prepareText(context.font(), nameTag);
            glyphRenderer.prepare(nameTag, Font.DisplayMode.NORMAL);
            preparedText.visit(glyphRenderer);
        }
    }

    private static Font.PreparedText prepareText(final Font font, final NameTagFeatureRenderer.Submit nameTag) {
        return font.prepareText(nameTag.text().getVisualOrderText(), nameTag.x(), nameTag.y(), nameTag.color(), false, false, nameTag.backgroundColor());
    }

    @Environment(EnvType.CLIENT)
    private static class GlyphRenderer implements Font.GlyphVisitor {
        private final MultiBufferSource bufferSource;
        private final Matrix4f pose = new Matrix4f();
        private int lightCoords = 15728880;
        private Font.DisplayMode displayMode = Font.DisplayMode.NORMAL;

        private GlyphRenderer(final MultiBufferSource bufferSource) {
            this.bufferSource = bufferSource;
        }

        public void prepare(final NameTagFeatureRenderer.Submit submit, final Font.DisplayMode displayMode) {
            this.pose.set(submit.pose());
            this.lightCoords = submit.lightCoords();
            this.displayMode = displayMode;
        }

        @Override
        public void acceptRenderable(final TextRenderable renderable) {
            VertexConsumer buffer = this.bufferSource.getBuffer(renderable.renderType(this.displayMode));
            renderable.render(this.pose, buffer, this.lightCoords, false);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Storage {
        private final List<NameTagFeatureRenderer.Submit> nameTagSubmitsSeethrough = new ArrayList<>();
        private final List<NameTagFeatureRenderer.Submit> nameTagSubmitsNormal = new ArrayList<>();

        public void add(
            final PoseStack poseStack,
            final @Nullable Vec3 nameTagAttachment,
            final int offset,
            final Component name,
            final boolean seeThrough,
            final int lightCoords,
            final CameraRenderState camera
        ) {
            if (nameTagAttachment != null) {
                Minecraft minecraft = Minecraft.getInstance();
                poseStack.pushPose();
                poseStack.translate(nameTagAttachment.x, nameTagAttachment.y + 0.5, nameTagAttachment.z);
                poseStack.mulPose(camera.orientation);
                poseStack.scale(0.025F, -0.025F, 0.025F);
                Matrix4f pose = new Matrix4f(poseStack.last().pose());
                float x = -minecraft.font.width(name) / 2.0F;
                int backgroundColor = (int)(minecraft.gameRenderer.gameRenderState().optionsRenderState.getBackgroundOpacity(0.25F) * 255.0F) << 24;
                if (seeThrough) {
                    this.nameTagSubmitsNormal
                        .add(new NameTagFeatureRenderer.Submit(pose, x, offset, name, LightCoordsUtil.lightCoordsWithEmission(lightCoords, 2), -1, 0));
                    this.nameTagSubmitsSeethrough.add(new NameTagFeatureRenderer.Submit(pose, x, offset, name, lightCoords, -2130706433, backgroundColor));
                } else {
                    this.nameTagSubmitsNormal.add(new NameTagFeatureRenderer.Submit(pose, x, offset, name, lightCoords, -2130706433, backgroundColor));
                }

                poseStack.popPose();
            }
        }

        public void clear() {
            this.nameTagSubmitsNormal.clear();
            this.nameTagSubmitsSeethrough.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public record Submit(Matrix4fc pose, float x, float y, Component text, int lightCoords, int color, int backgroundColor) implements TranslucentSubmit {
        @Override
        public float distanceToCameraSq() {
            return TranslucentSubmit.computeDistanceToCameraSq(this.pose);
        }
    }
}


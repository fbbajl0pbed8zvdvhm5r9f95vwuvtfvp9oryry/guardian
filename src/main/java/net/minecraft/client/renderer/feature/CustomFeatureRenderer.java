package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

@Environment(EnvType.CLIENT)
public class CustomFeatureRenderer {
    public void renderSolid(final SubmitNodeCollection nodeCollection, final FeatureFrameContext context) {
        CustomFeatureRenderer.Storage storage = nodeCollection.getCustomGeometrySubmits();

        for (Entry<RenderType, List<CustomFeatureRenderer.Submit>> entry : storage.solidCustomGeometrySubmits.entrySet()) {
            for (CustomFeatureRenderer.Submit submit : entry.getValue()) {
                VertexConsumer buffer = context.bufferSource().getBuffer(entry.getKey());
                submit.customGeometryRenderer().render(submit.pose(), buffer);
                this.renderOutline(submit, context.outlineBufferSource());
            }
        }
    }

    public void renderTranslucent(final SubmitNodeCollection nodeCollection, final FeatureFrameContext context) {
        CustomFeatureRenderer.Storage storage = nodeCollection.getCustomGeometrySubmits();

        for (Entry<RenderType, List<CustomFeatureRenderer.Submit>> entry : storage.translucentCustomGeometrySubmits.entrySet()) {
            for (CustomFeatureRenderer.Submit submit : entry.getValue()) {
                VertexConsumer buffer = context.bufferSource().getBuffer(entry.getKey());
                submit.customGeometryRenderer().render(submit.pose(), buffer);
                this.renderOutline(submit, context.outlineBufferSource());
            }
        }
    }

    public void renderOutline(final CustomFeatureRenderer.Submit submit, final OutlineBufferSource outlineBufferSource) {
        RenderType renderType = submit.renderType();
        int outlineColor = submit.outlineColor();
        if (outlineColor != 0 && (renderType.outline().isPresent() || renderType.isOutline())) {
            outlineBufferSource.setColor(outlineColor);
            VertexConsumer outlineBuffer = outlineBufferSource.getBuffer(renderType);
            submit.customGeometryRenderer().render(submit.pose(), outlineBuffer);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Storage {
        private final Map<RenderType, List<CustomFeatureRenderer.Submit>> solidCustomGeometrySubmits = new HashMap<>();
        private final Map<RenderType, List<CustomFeatureRenderer.Submit>> translucentCustomGeometrySubmits = new HashMap<>();
        private final Set<RenderType> solidCustomGeometrySubmitsUsage = new ObjectOpenHashSet<>();
        private final Set<RenderType> translucentCustomGeometrySubmitsUsage = new ObjectOpenHashSet<>();

        public void add(
            final PoseStack poseStack,
            final RenderType renderType,
            final int outlineColor,
            final SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer
        ) {
            CustomFeatureRenderer.Submit submit = new CustomFeatureRenderer.Submit(poseStack.last().copy(), renderType, outlineColor, customGeometryRenderer);
            if (!renderType.hasBlending()) {
                this.solidCustomGeometrySubmits.computeIfAbsent(renderType, rt -> new ArrayList<>()).add(submit);
            } else {
                this.translucentCustomGeometrySubmits.computeIfAbsent(renderType, rt -> new ArrayList<>()).add(submit);
            }
        }

        public void clear() {
            for (Entry<RenderType, List<CustomFeatureRenderer.Submit>> entry : this.solidCustomGeometrySubmits.entrySet()) {
                if (!entry.getValue().isEmpty()) {
                    this.solidCustomGeometrySubmitsUsage.add(entry.getKey());
                    entry.getValue().clear();
                }
            }

            for (Entry<RenderType, List<CustomFeatureRenderer.Submit>> entryx : this.translucentCustomGeometrySubmits.entrySet()) {
                if (!entryx.getValue().isEmpty()) {
                    this.translucentCustomGeometrySubmitsUsage.add(entryx.getKey());
                    entryx.getValue().clear();
                }
            }
        }

        public void endFrame() {
            this.solidCustomGeometrySubmits.keySet().removeIf(renderType -> !this.solidCustomGeometrySubmitsUsage.contains(renderType));
            this.solidCustomGeometrySubmitsUsage.clear();
            this.translucentCustomGeometrySubmits.keySet().removeIf(renderType -> !this.translucentCustomGeometrySubmitsUsage.contains(renderType));
            this.translucentCustomGeometrySubmitsUsage.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public record Submit(PoseStack.Pose pose, RenderType renderType, int outlineColor, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
    }
}


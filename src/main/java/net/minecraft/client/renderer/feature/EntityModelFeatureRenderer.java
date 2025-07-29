package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeStorage;

@Environment(EnvType.CLIENT)
public class EntityModelFeatureRenderer {
    private final PoseStack poseStack = new PoseStack();

    public void render(SubmitNodeStorage submitNodeStorage, MultiBufferSource.BufferSource bufferSource, OutlineBufferSource outlineBufferSource) {
        for (Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> map : submitNodeStorage.getModelSubmits().values()) {
            for (Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> entry : map.entrySet()) {
                VertexConsumer vertexConsumer = bufferSource.getBuffer(entry.getKey());

                for (SubmitNodeStorage.ModelSubmit<?> modelSubmit : entry.getValue()) {
                    this.renderModel(modelSubmit, entry.getKey(), vertexConsumer, outlineBufferSource);
                }
            }
        }
    }

    private <S> void renderModel(
        SubmitNodeStorage.ModelSubmit<S> modelSubmit, RenderType renderType, VertexConsumer vertexConsumer, OutlineBufferSource outlineBufferSource
    ) {
        this.poseStack.pushPose();
        this.poseStack.last().set(modelSubmit.pose());
        Model<? super S> model = modelSubmit.model();
        VertexConsumer vertexConsumer2 = modelSubmit.sprite() == null ? vertexConsumer : modelSubmit.sprite().wrap(vertexConsumer);
        model.setupAnim(modelSubmit.state());
        model.renderToBuffer(this.poseStack, vertexConsumer2, modelSubmit.lightCoords(), modelSubmit.overlayCoords(), modelSubmit.tintedColor());
        if (modelSubmit.outlineColor() != 0 && renderType.outline().isPresent()) {
            outlineBufferSource.setColor(modelSubmit.outlineColor());
            VertexConsumer vertexConsumer3 = outlineBufferSource.getBuffer(renderType);
            model.renderToBuffer(
                this.poseStack,
                modelSubmit.sprite() == null ? vertexConsumer3 : modelSubmit.sprite().wrap(vertexConsumer3),
                modelSubmit.lightCoords(),
                modelSubmit.overlayCoords(),
                modelSubmit.tintedColor()
            );
        }

        this.poseStack.popPose();
    }
}


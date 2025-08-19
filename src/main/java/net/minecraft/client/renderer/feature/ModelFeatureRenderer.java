package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.resources.model.ModelBakery;

@Environment(EnvType.CLIENT)
public class ModelFeatureRenderer {
    private final PoseStack poseStack = new PoseStack();

    public void render(
        SubmitNodeCollection submitNodeCollection,
        MultiBufferSource.BufferSource bufferSource,
        OutlineBufferSource outlineBufferSource,
        MultiBufferSource.BufferSource bufferSource2
    ) {
        this.renderBatch(bufferSource, outlineBufferSource, submitNodeCollection.getOpaqueModelSubmits(), bufferSource2);
        submitNodeCollection.getTranslucentModelSubmits()
            .sort(Comparator.comparingDouble(translucentModelSubmit -> -translucentModelSubmit.position().lengthSquared()));
        this.renderTranslucents(bufferSource, outlineBufferSource, submitNodeCollection.getTranslucentModelSubmits(), bufferSource2);
    }

    private void renderTranslucents(
        MultiBufferSource.BufferSource bufferSource,
        OutlineBufferSource outlineBufferSource,
        List<SubmitNodeStorage.TranslucentModelSubmit<?>> list,
        MultiBufferSource.BufferSource bufferSource2
    ) {
        for (SubmitNodeStorage.TranslucentModelSubmit<?> translucentModelSubmit : list) {
            this.renderModel(
                translucentModelSubmit.modelSubmit(),
                translucentModelSubmit.renderType(),
                bufferSource.getBuffer(translucentModelSubmit.renderType()),
                outlineBufferSource,
                bufferSource2
            );
        }
    }

    private void renderBatch(
        MultiBufferSource.BufferSource bufferSource,
        OutlineBufferSource outlineBufferSource,
        Map<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> map,
        MultiBufferSource.BufferSource bufferSource2
    ) {
        for (Entry<RenderType, List<SubmitNodeStorage.ModelSubmit<?>>> entry : map.entrySet()) {
            VertexConsumer vertexConsumer = bufferSource.getBuffer(entry.getKey());

            for (SubmitNodeStorage.ModelSubmit<?> modelSubmit : entry.getValue()) {
                this.renderModel(modelSubmit, entry.getKey(), vertexConsumer, outlineBufferSource, bufferSource2);
            }
        }
    }

    private <S> void renderModel(
        SubmitNodeStorage.ModelSubmit<S> modelSubmit,
        RenderType renderType,
        VertexConsumer vertexConsumer,
        OutlineBufferSource outlineBufferSource,
        MultiBufferSource.BufferSource bufferSource
    ) {
        this.poseStack.pushPose();
        this.poseStack.last().set(modelSubmit.pose());
        Model<? super S> model = modelSubmit.model();
        VertexConsumer vertexConsumer2 = modelSubmit.sprite() == null ? vertexConsumer : modelSubmit.sprite().wrap(vertexConsumer);
        model.setupAnim(modelSubmit.state());
        model.renderToBuffer(this.poseStack, vertexConsumer2, modelSubmit.lightCoords(), modelSubmit.overlayCoords(), modelSubmit.tintedColor());
        if (modelSubmit.outlineColor() != 0 && (renderType.outline().isPresent() || renderType.isOutline())) {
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

        if (modelSubmit.crumblingOverlay() != null && renderType.affectsCrumbling() && modelSubmit.crumblingOverlay().progress() != 0) {
            VertexConsumer vertexConsumer4 = new SheetedDecalTextureGenerator(
                bufferSource.getBuffer(ModelBakery.DESTROY_TYPES.get(modelSubmit.crumblingOverlay().progress())),
                modelSubmit.crumblingOverlay().cameraPose(),
                1.0F
            );
            model.renderToBuffer(
                this.poseStack,
                modelSubmit.sprite() == null ? vertexConsumer4 : modelSubmit.sprite().wrap(vertexConsumer4),
                modelSubmit.lightCoords(),
                modelSubmit.overlayCoords(),
                modelSubmit.tintedColor()
            );
        }

        this.poseStack.popPose();
    }

    @Environment(EnvType.CLIENT)
    public record CrumblingOverlay(int progress, PoseStack.Pose cameraPose) {
    }
}


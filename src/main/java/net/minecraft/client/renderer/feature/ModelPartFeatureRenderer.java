package net.minecraft.client.renderer.feature;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelBakery;

@Environment(EnvType.CLIENT)
public class ModelPartFeatureRenderer {
    private final PoseStack poseStack = new PoseStack();

    public void render(SubmitNodeCollection submitNodeCollection, MultiBufferSource.BufferSource bufferSource, MultiBufferSource.BufferSource bufferSource2) {
        for (Entry<RenderType, List<SubmitNodeStorage.ModelPartSubmit>> entry : submitNodeCollection.getModelPartSubmits().entrySet()) {
            RenderType renderType = entry.getKey();
            List<SubmitNodeStorage.ModelPartSubmit> list = entry.getValue();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);

            for (SubmitNodeStorage.ModelPartSubmit modelPartSubmit : list) {
                VertexConsumer vertexConsumer2;
                if (modelPartSubmit.sprite() != null) {
                    if (modelPartSubmit.hasFoil()) {
                        vertexConsumer2 = modelPartSubmit.sprite().wrap(ItemRenderer.getFoilBuffer(bufferSource, renderType, modelPartSubmit.sheeted(), true));
                    } else {
                        vertexConsumer2 = modelPartSubmit.sprite().wrap(vertexConsumer);
                    }
                } else if (modelPartSubmit.hasFoil()) {
                    vertexConsumer2 = ItemRenderer.getFoilBuffer(bufferSource, renderType, modelPartSubmit.sheeted(), true);
                } else {
                    vertexConsumer2 = vertexConsumer;
                }

                this.poseStack.last().set(modelPartSubmit.pose());
                modelPartSubmit.modelPart()
                    .render(this.poseStack, vertexConsumer2, modelPartSubmit.lightCoords(), modelPartSubmit.overlayCoords(), modelPartSubmit.tintedColor());
                if (modelPartSubmit.crumblingOverlay() != null) {
                    VertexConsumer vertexConsumer6 = new SheetedDecalTextureGenerator(
                        bufferSource2.getBuffer(ModelBakery.DESTROY_TYPES.get(modelPartSubmit.crumblingOverlay().progress())),
                        modelPartSubmit.crumblingOverlay().cameraPose(),
                        1.0F
                    );
                    modelPartSubmit.modelPart()
                        .render(this.poseStack, vertexConsumer6, modelPartSubmit.lightCoords(), modelPartSubmit.overlayCoords(), modelPartSubmit.tintedColor());
                }
            }
        }
    }
}


package net.minecraft.client.render.command;

import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11793$class_12049;
import net.minecraft.client.render.OverlayVertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class ModelPartCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(BatchingRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers, VertexConsumerProvider.Immediate immediate) {
        class_11793$class_12049 lvt4 = queue.getModelPartCommands();

        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelPartCommand>> entry : lvt4.field_62985.entrySet()) {
            RenderLayer renderLayer = entry.getKey();
            List<OrderedRenderCommandQueueImpl.ModelPartCommand> list = entry.getValue();
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(renderLayer);

            for (OrderedRenderCommandQueueImpl.ModelPartCommand modelPartCommand : list) {
                VertexConsumer vertexConsumer2;
                if (modelPartCommand.sprite() != null) {
                    if (modelPartCommand.hasGlint()) {
                        vertexConsumer2 = modelPartCommand.sprite()
                            .getTextureSpecificVertexConsumer(ItemRenderer.getItemGlintConsumer(vertexConsumers, renderLayer, modelPartCommand.sheeted(), true));
                    } else {
                        vertexConsumer2 = modelPartCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer);
                    }
                } else if (modelPartCommand.hasGlint()) {
                    vertexConsumer2 = ItemRenderer.getItemGlintConsumer(vertexConsumers, renderLayer, modelPartCommand.sheeted(), true);
                } else {
                    vertexConsumer2 = vertexConsumer;
                }

                this.matrices.peek().copy(modelPartCommand.matricesEntry());
                modelPartCommand.modelPart()
                    .render(this.matrices, vertexConsumer2, modelPartCommand.lightCoords(), modelPartCommand.overlayCoords(), modelPartCommand.tintedColor());
                if (modelPartCommand.crumblingOverlay() != null) {
                    VertexConsumer vertexConsumer6 = new OverlayVertexConsumer(
                        immediate.getBuffer(ModelBaker.BLOCK_DESTRUCTION_RENDER_LAYERS.get(modelPartCommand.crumblingOverlay().progress())),
                        modelPartCommand.crumblingOverlay().cameraMatricesEntry(),
                        1.0F
                    );
                    modelPartCommand.modelPart()
                        .render(
                            this.matrices, vertexConsumer6, modelPartCommand.lightCoords(), modelPartCommand.overlayCoords(), modelPartCommand.tintedColor()
                        );
                }
            }
        }
    }
}


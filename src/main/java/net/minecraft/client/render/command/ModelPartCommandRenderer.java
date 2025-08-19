package net.minecraft.client.render.command;

import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class ModelPartCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(BatchingRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers) {
        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelPartCommand>> entry : queue.getModelPartCommands().entrySet()) {
            RenderLayer renderLayer = entry.getKey();
            List<OrderedRenderCommandQueueImpl.ModelPartCommand> list = entry.getValue();
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(renderLayer);

            for (OrderedRenderCommandQueueImpl.ModelPartCommand modelPartCommand : list) {
                VertexConsumer vertexConsumer2;
                if (modelPartCommand.sprite() != null) {
                    if (modelPartCommand.hasGlint()) {
                        vertexConsumer2 = modelPartCommand.sprite()
                            .getTextureSpecificVertexConsumer(
                                ItemRenderer.getItemGlintConsumer(vertexConsumers, renderLayer, modelPartCommand.sheeted(), modelPartCommand.hasGlint())
                            );
                    } else {
                        vertexConsumer2 = modelPartCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer);
                    }
                } else {
                    vertexConsumer2 = vertexConsumer;
                }

                this.matrices.peek().copy(modelPartCommand.matricesEntry());
                modelPartCommand.modelPart()
                    .render(this.matrices, vertexConsumer2, modelPartCommand.lightCoords(), modelPartCommand.overlayCoords(), modelPartCommand.tintedColor());
            }
        }
    }
}


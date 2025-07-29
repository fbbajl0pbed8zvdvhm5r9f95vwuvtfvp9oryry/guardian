package net.minecraft.client.render.entity.command;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class ModelCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(
        BatchingEntityRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers, OutlineVertexConsumerProvider outlineVertexConsumers
    ) {
        for (Map<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> map : queue.modelCommands().values()) {
            for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.ModelCommand<?>>> entry : map.entrySet()) {
                VertexConsumer vertexConsumer = vertexConsumers.getBuffer(entry.getKey());

                for (BatchingEntityRenderCommandQueue.ModelCommand<?> modelCommand : entry.getValue()) {
                    this.render(modelCommand, entry.getKey(), vertexConsumer, outlineVertexConsumers);
                }
            }
        }
    }

    private <S> void render(
        BatchingEntityRenderCommandQueue.ModelCommand<S> modelCommand,
        RenderLayer renderLayer,
        VertexConsumer vertexConsumer,
        OutlineVertexConsumerProvider outlineVertexConsumers
    ) {
        this.matrices.push();
        this.matrices.peek().copy(modelCommand.pose());
        Model<? super S> model = modelCommand.model();
        VertexConsumer vertexConsumer2 = modelCommand.sprite() == null
            ? vertexConsumer
            : modelCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer);
        model.setAngles(modelCommand.state());
        model.render(this.matrices, vertexConsumer2, modelCommand.lightCoords(), modelCommand.overlayCoords(), modelCommand.tintedColor());
        if (modelCommand.outlineColor() != 0 && renderLayer.getAffectedOutline().isPresent()) {
            outlineVertexConsumers.setColor(modelCommand.outlineColor());
            VertexConsumer vertexConsumer3 = outlineVertexConsumers.getBuffer(renderLayer);
            model.render(
                this.matrices,
                modelCommand.sprite() == null ? vertexConsumer3 : modelCommand.sprite().getTextureSpecificVertexConsumer(vertexConsumer3),
                modelCommand.lightCoords(),
                modelCommand.overlayCoords(),
                modelCommand.tintedColor()
            );
        }

        this.matrices.pop();
    }
}


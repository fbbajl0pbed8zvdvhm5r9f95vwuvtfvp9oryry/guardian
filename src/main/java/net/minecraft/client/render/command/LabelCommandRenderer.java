package net.minecraft.client.render.command;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class LabelCommandRenderer {
    public void render(BatchingRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers, TextRenderer renderer) {
        queue.getSeeThroughLabelCommands().sort(Comparator.comparing(OrderedRenderCommandQueueImpl.LabelCommand::distanceToCameraSq).reversed());

        for (OrderedRenderCommandQueueImpl.LabelCommand labelCommand : queue.getSeeThroughLabelCommands()) {
            renderer.draw(
                labelCommand.text(),
                labelCommand.x(),
                labelCommand.y(),
                labelCommand.color(),
                false,
                labelCommand.matricesEntry(),
                vertexConsumers,
                TextRenderer.TextLayerType.SEE_THROUGH,
                labelCommand.backgroundColor(),
                labelCommand.lightCoords()
            );
        }

        for (OrderedRenderCommandQueueImpl.LabelCommand labelCommand2 : queue.getLabelCommands()) {
            renderer.draw(
                labelCommand2.text(),
                labelCommand2.x(),
                labelCommand2.y(),
                labelCommand2.color(),
                false,
                labelCommand2.matricesEntry(),
                vertexConsumers,
                TextRenderer.TextLayerType.NORMAL,
                labelCommand2.backgroundColor(),
                labelCommand2.lightCoords()
            );
        }
    }
}


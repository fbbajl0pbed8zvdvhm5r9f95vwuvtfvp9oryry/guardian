package net.minecraft.client.render.command;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11689$class_12050;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class LabelCommandRenderer {
    public void render(BatchingRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers, TextRenderer renderer) {
        class_11689$class_12050 lvt4 = queue.method_74770();
        lvt4.field_62987.sort(Comparator.comparing(OrderedRenderCommandQueueImpl.LabelCommand::distanceToCameraSq).reversed());

        for (OrderedRenderCommandQueueImpl.LabelCommand labelCommand : lvt4.field_62987) {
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

        for (OrderedRenderCommandQueueImpl.LabelCommand labelCommand2 : lvt4.field_62988) {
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


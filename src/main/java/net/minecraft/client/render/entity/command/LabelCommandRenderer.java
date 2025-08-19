package net.minecraft.client.render.entity.command;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class LabelCommandRenderer {
    public void render(class_11788 queue, VertexConsumerProvider.Immediate vertexConsumers, TextRenderer renderer) {
        queue.method_73509().sort(Comparator.comparing(BatchingEntityRenderCommandQueue.LabelCommand::distanceToCameraSq).reversed());

        for (BatchingEntityRenderCommandQueue.LabelCommand labelCommand : queue.method_73509()) {
            renderer.draw(
                labelCommand.text(),
                labelCommand.x(),
                labelCommand.y(),
                labelCommand.color(),
                false,
                labelCommand.pose(),
                vertexConsumers,
                TextRenderer.TextLayerType.SEE_THROUGH,
                labelCommand.backgroundColor(),
                labelCommand.lightCoords()
            );
        }

        for (BatchingEntityRenderCommandQueue.LabelCommand labelCommand2 : queue.method_73511()) {
            renderer.draw(
                labelCommand2.text(),
                labelCommand2.x(),
                labelCommand2.y(),
                labelCommand2.color(),
                false,
                labelCommand2.pose(),
                vertexConsumers,
                TextRenderer.TextLayerType.NORMAL,
                labelCommand2.backgroundColor(),
                labelCommand2.lightCoords()
            );
        }
    }
}


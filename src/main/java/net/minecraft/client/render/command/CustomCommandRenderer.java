package net.minecraft.client.render.command;

import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11682$class_12047;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class CustomCommandRenderer {
    public void render(BatchingRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers) {
        class_11682$class_12047 lvt3 = queue.getCustomCommands();

        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.CustomCommand>> entry : lvt3.field_62980.entrySet()) {
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(entry.getKey());

            for (OrderedRenderCommandQueueImpl.CustomCommand customCommand : entry.getValue()) {
                customCommand.customRenderer().render(customCommand.matricesEntry(), vertexConsumer);
            }
        }
    }
}


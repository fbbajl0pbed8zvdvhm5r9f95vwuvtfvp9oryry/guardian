package net.minecraft.client.render.command;

import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class CustomCommandRenderer {
    public void render(BatchingRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers) {
        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.CustomCommand>> entry : queue.getCustomCommands().entrySet()) {
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(entry.getKey());

            for (OrderedRenderCommandQueueImpl.CustomCommand customCommand : entry.getValue()) {
                customCommand.customRenderer().render(customCommand.matricesEntry(), vertexConsumer);
            }
        }
    }
}


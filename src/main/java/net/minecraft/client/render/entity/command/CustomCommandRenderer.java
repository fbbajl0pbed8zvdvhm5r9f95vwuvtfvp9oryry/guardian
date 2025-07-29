package net.minecraft.client.render.entity.command;

import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class CustomCommandRenderer {
    public void render(BatchingEntityRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers) {
        for (Entry<RenderLayer, List<BatchingEntityRenderCommandQueue.CustomCommand>> entry : queue.customCommands().entrySet()) {
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(entry.getKey());

            for (BatchingEntityRenderCommandQueue.CustomCommand customCommand : entry.getValue()) {
                customCommand.customGeometryRenderer().render(customCommand.pose(), vertexConsumer);
            }
        }
    }
}


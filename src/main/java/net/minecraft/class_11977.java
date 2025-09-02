package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.BatchingRenderCommandQueue;

@Environment(EnvType.CLIENT)
public class class_11977 {
    public void method_74407(BatchingRenderCommandQueue batchingRenderCommandQueue, VertexConsumerProvider.Immediate immediate) {
        for (class_11659$class_11947 lvt4 : batchingRenderCommandQueue.method_74330()) {
            lvt4.render(immediate);
        }
    }
}


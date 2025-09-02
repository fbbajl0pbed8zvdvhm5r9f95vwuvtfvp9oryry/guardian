package net.minecraft.client.render.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public interface OrderedRenderCommandQueue extends RenderCommandQueue {
    RenderCommandQueue getBatchingQueue(int order);

    @Environment(EnvType.CLIENT)
    interface Custom {
        void render(MatrixStack.Entry matricesEntry, VertexConsumer vertexConsumer);
    }

    @Environment(EnvType.CLIENT)
    interface LayeredCustom {
        void render(VertexConsumerProvider.Immediate vertexConsumers);
    }
}


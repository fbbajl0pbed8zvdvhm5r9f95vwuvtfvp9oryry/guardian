package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class ItemCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(BatchingEntityRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers) {
        for (BatchingEntityRenderCommandQueue.ItemCommand itemCommand : queue.itemCommands()) {
            this.matrices.push();
            this.matrices.peek().copy(itemCommand.pose());
            itemCommand.state().render(this.matrices, vertexConsumers, itemCommand.lightCoords(), itemCommand.overlayCoords());
            this.matrices.pop();
        }
    }
}


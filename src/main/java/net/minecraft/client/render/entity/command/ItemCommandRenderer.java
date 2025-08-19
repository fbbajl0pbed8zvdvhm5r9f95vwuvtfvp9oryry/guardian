package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class ItemCommandRenderer {
    private final MatrixStack matrices = new MatrixStack();

    public void render(class_11788 queue, VertexConsumerProvider.Immediate vertexConsumers) {
        for (BatchingEntityRenderCommandQueue.ItemCommand itemCommand : queue.method_73522()) {
            this.matrices.push();
            this.matrices.peek().copy(itemCommand.pose());
            ItemRenderer.renderItem(
                itemCommand.displayContext(),
                this.matrices,
                vertexConsumers,
                itemCommand.lightCoords(),
                itemCommand.overlayCoords(),
                itemCommand.tintLayers(),
                itemCommand.quads(),
                itemCommand.renderType(),
                itemCommand.foilType()
            );
            this.matrices.pop();
        }
    }
}


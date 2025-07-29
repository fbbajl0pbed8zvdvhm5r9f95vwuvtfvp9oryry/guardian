package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class TextCommandRenderer {
    public void render(BatchingEntityRenderCommandQueue queue, VertexConsumerProvider.Immediate vertexConsumers) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;

        for (BatchingEntityRenderCommandQueue.TextCommand textCommand : queue.textCommands()) {
            textRenderer.draw(
                textCommand.string(),
                textCommand.x(),
                textCommand.y(),
                textCommand.color(),
                textCommand.dropShadow(),
                textCommand.pose(),
                vertexConsumers,
                textCommand.displayMode(),
                textCommand.backgroundColor(),
                textCommand.lightCoords()
            );
        }
    }
}


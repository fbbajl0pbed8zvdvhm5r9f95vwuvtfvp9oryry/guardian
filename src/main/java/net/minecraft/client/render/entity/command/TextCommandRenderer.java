package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;

@Environment(EnvType.CLIENT)
public class TextCommandRenderer {
    public void render(class_11788 queue, VertexConsumerProvider.Immediate vertexConsumers) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;

        for (BatchingEntityRenderCommandQueue.TextCommand textCommand : queue.method_73513()) {
            if (textCommand.outlineColor() == 0) {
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
            } else {
                textRenderer.drawWithOutline(
                    textCommand.string(),
                    textCommand.x(),
                    textCommand.y(),
                    textCommand.color(),
                    textCommand.outlineColor(),
                    textCommand.pose(),
                    vertexConsumers,
                    textCommand.lightCoords()
                );
            }
        }
    }
}


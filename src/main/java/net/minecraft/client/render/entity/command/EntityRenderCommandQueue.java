package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11785;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public interface EntityRenderCommandQueue extends class_11785 {
    class_11785 method_73529(int i);

    @Environment(EnvType.CLIENT)
    interface Custom {
        void render(MatrixStack.Entry matricesEntry, VertexConsumer vertexConsumer);
    }
}


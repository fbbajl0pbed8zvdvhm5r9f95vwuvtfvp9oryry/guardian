package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;

@Environment(EnvType.CLIENT)
public interface class_11942 {
    void submit(OrderedRenderCommandQueue orderedRenderCommandQueue);

    default void method_74316() {
    }
}


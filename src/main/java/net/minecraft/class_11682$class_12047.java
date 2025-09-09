package net.minecraft;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class class_11682$class_12047 {
    final Map<RenderLayer, List<OrderedRenderCommandQueueImpl.CustomCommand>> field_62980 = new HashMap<>();
    private final Set<RenderLayer> field_62981 = new ObjectOpenHashSet<>();

    public void method_74813(MatrixStack matrixStack, RenderLayer renderLayer, OrderedRenderCommandQueue.Custom custom) {
        List<OrderedRenderCommandQueueImpl.CustomCommand> list = this.field_62980.computeIfAbsent(renderLayer, renderLayerx -> new ArrayList<>());
        list.add(new OrderedRenderCommandQueueImpl.CustomCommand(matrixStack.peek().copy(), custom));
    }

    public void method_74812() {
        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.CustomCommand>> entry : this.field_62980.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                this.field_62981.add(entry.getKey());
                entry.getValue().clear();
            }
        }
    }

    public void method_74815() {
        this.field_62980.keySet().removeIf(renderLayer -> !this.field_62981.contains(renderLayer));
        this.field_62981.clear();
    }
}


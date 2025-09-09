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
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;

@Environment(EnvType.CLIENT)
public class class_11793$class_12049 {
    final Map<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelPartCommand>> field_62985 = new HashMap<>();
    private final Set<RenderLayer> field_62986 = new ObjectOpenHashSet<>();

    public void method_74825(RenderLayer renderLayer, OrderedRenderCommandQueueImpl.ModelPartCommand modelPartCommand) {
        this.field_62985.computeIfAbsent(renderLayer, renderLayerx -> new ArrayList<>()).add(modelPartCommand);
    }

    public void method_74823() {
        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelPartCommand>> entry : this.field_62985.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                this.field_62986.add(entry.getKey());
                entry.getValue().clear();
            }
        }
    }

    public void method_74826() {
        this.field_62985.keySet().removeIf(renderLayer -> !this.field_62986.contains(renderLayer));
        this.field_62986.clear();
    }
}


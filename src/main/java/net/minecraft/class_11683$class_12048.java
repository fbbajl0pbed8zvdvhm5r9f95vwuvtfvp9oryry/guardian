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
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class class_11683$class_12048 {
    final Map<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>> field_62982 = new HashMap<>();
    final List<OrderedRenderCommandQueueImpl.BlendedModelCommand<?>> field_62983 = new ArrayList<>();
    private final Set<RenderLayer> field_62984 = new ObjectOpenHashSet<>();

    public void method_74820(RenderLayer renderLayer, OrderedRenderCommandQueueImpl.ModelCommand<?> modelCommand) {
        if (renderLayer.getRenderPipeline().getBlendFunction().isEmpty()) {
            this.field_62982.computeIfAbsent(renderLayer, renderLayerx -> new ArrayList<>()).add(modelCommand);
        } else {
            Vector3f vector3f = modelCommand.matricesEntry().getPositionMatrix().transformPosition(new Vector3f());
            this.field_62983.add(new OrderedRenderCommandQueueImpl.BlendedModelCommand<>(modelCommand, renderLayer, vector3f));
        }
    }

    public void method_74818() {
        this.field_62983.clear();

        for (Entry<RenderLayer, List<OrderedRenderCommandQueueImpl.ModelCommand<?>>> entry : this.field_62982.entrySet()) {
            List<OrderedRenderCommandQueueImpl.ModelCommand<?>> list = entry.getValue();
            if (!list.isEmpty()) {
                this.field_62984.add(entry.getKey());
                list.clear();
            }
        }
    }

    public void method_74821() {
        this.field_62982.keySet().removeIf(renderLayer -> !this.field_62984.contains(renderLayer));
        this.field_62984.clear();
    }
}


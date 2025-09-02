package net.minecraft;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;

@Environment(EnvType.CLIENT)
public class class_11943 {
    public final List<class_11942> field_62648 = new ArrayList<>();

    public void method_74317() {
        this.field_62648.forEach(class_11942::method_74316);
        this.field_62648.clear();
    }

    public void method_74318(class_11942 lvt1) {
        this.field_62648.add(lvt1);
    }

    public void method_74319(OrderedRenderCommandQueueImpl orderedRenderCommandQueueImpl) {
        for (class_11942 lvt3 : this.field_62648) {
            lvt3.submit(orderedRenderCommandQueueImpl);
        }
    }
}


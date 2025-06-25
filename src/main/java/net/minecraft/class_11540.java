package net.minecraft;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderState;

@Environment(EnvType.CLIENT)
public class class_11540 extends ItemRenderState {
    private final List<Object> field_61069 = new ArrayList<>();

    @Override
    public void addModelKey(Object modelKey) {
        this.field_61069.add(modelKey);
    }

    public Object method_72239() {
        return this.field_61069;
    }
}


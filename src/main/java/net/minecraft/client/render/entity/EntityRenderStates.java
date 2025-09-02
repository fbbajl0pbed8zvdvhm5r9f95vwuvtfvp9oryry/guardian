package net.minecraft.client.render.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11954;
import net.minecraft.client.render.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class EntityRenderStates {
    public final List<EntityRenderState> states = new ArrayList<>();
    public final List<class_11954> field_62646 = new ArrayList<>();
    public boolean hasOutline;

    public void clear() {
        this.states.clear();
        this.field_62646.clear();
        this.hasOutline = false;
    }
}


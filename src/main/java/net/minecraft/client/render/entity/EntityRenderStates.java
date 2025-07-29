package net.minecraft.client.render.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class EntityRenderStates {
    public final List<EntityRenderState> states = new ArrayList<>();
    public boolean hasOutline;

    public void clear() {
        this.states.clear();
        this.hasOutline = false;
    }
}


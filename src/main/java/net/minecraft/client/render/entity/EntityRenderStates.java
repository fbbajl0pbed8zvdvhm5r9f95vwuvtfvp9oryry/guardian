package net.minecraft.client.render.entity;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class EntityRenderStates {
    public final List<EntityRenderState> entityStates = new ArrayList<>();
    public final List<BlockEntityRenderState> blockEntityRenderStates = new ArrayList<>();
    public boolean hasOutline;

    public void clear() {
        this.entityStates.clear();
        this.blockEntityRenderStates.clear();
        this.hasOutline = false;
    }
}


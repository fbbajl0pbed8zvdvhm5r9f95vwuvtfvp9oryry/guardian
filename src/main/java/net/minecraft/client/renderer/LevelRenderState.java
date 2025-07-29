package net.minecraft.client.renderer;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class LevelRenderState {
    public final List<EntityRenderState> entityRenderStates = new ArrayList<>();
    public boolean haveGlowingEntities;

    public void reset() {
        this.entityRenderStates.clear();
        this.haveGlowingEntities = false;
    }
}


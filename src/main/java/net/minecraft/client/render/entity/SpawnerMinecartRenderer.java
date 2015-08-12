package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;

@Environment(EnvType.CLIENT)
public class SpawnerMinecartRenderer extends MinecartRenderer<SpawnerMinecartEntity> {
    public SpawnerMinecartRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected void renderBlockInMinecart(SpawnerMinecartEntity spawnerMinecartEntity, float f, BlockState blockState) {
        super.renderBlockInMinecart(spawnerMinecartEntity, f, blockState);
    }
}


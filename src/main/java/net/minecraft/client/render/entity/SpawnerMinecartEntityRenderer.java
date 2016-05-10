package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;

@Environment(EnvType.CLIENT)
public class SpawnerMinecartEntityRenderer extends MinecartEntityRenderer<SpawnerMinecartEntity> {
    public SpawnerMinecartEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected void method_12465(SpawnerMinecartEntity spawnerMinecartEntity, float f, BlockState blockState) {
        super.method_5180(spawnerMinecartEntity, f, blockState);
    }
}


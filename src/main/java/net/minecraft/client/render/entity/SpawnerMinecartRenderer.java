package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.entity.MobSpawnerRenderer;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;

@Environment(EnvType.CLIENT)
public class SpawnerMinecartRenderer extends MinecartRenderer {
    public SpawnerMinecartRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    protected void renderBlockInMinecart(SpawnerMinecartEntity var1, float var2, BlockState var3) {
        super.renderBlockInMinecart(var1, var2, var3);
        if (var3.getBlock() == Blocks.MOB_SPAWNER) {
            MobSpawnerRenderer.renderDisplayEntity(var1.getSpawner(), var1.x, var1.y, var1.z, var2);
        }
    }
}


package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.block.entity.MobSpawnerRenderer;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;

@Environment(EnvType.CLIENT)
public class SpawnerMinecartRenderer extends MinecartRenderer {
    public SpawnerMinecartRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    protected void renderBlockInMinecart(SpawnerMinecartEntity var1, float var2, Block var3, int var4) {
        super.renderBlockInMinecart(var1, var2, var3, var4);
        if (var3 == Blocks.MOB_SPAWNER) {
            MobSpawnerRenderer.renderDisplayEntity(var1.getSpawner(), var1.x, var1.y, var1.z, var2);
        }
    }
}


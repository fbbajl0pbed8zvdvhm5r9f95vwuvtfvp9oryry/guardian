package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.block.entity.MobSpawnerBlockEntityRenderer;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;

@Environment(EnvType.CLIENT)
public class SpawnerMinecartEntityRenderer extends MinecartEntityRenderer {
    protected void method_5181(SpawnerMinecartEntity var1, float var2, Block var3, int var4) {
        super.method_5180(var1, var2, var3, var4);
        if (var3 == Blocks.SPAWNER) {
            MobSpawnerBlockEntityRenderer.renderEntity(var1.getSpawnerBehavior(), var1.x, var1.y, var1.z, var2);
        }
    }
}


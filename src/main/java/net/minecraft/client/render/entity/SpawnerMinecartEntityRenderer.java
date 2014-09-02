package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.block.entity.MobSpawnerBlockEntityRenderer;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;

@Environment(EnvType.CLIENT)
public class SpawnerMinecartEntityRenderer extends MinecartEntityRenderer {
    public SpawnerMinecartEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    protected void method_5181(SpawnerMinecartEntity var1, float var2, BlockState var3) {
        super.method_5180(var1, var2, var3);
        if (var3.getBlock() == Blocks.SPAWNER) {
            MobSpawnerBlockEntityRenderer.renderEntity(var1.getSpawnerBehavior(), var1.x, var1.y, var1.z, var2);
        }
    }
}


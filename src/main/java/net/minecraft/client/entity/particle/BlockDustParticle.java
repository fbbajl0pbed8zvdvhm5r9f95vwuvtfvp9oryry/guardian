package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockDustParticle extends BlockParticle {
    protected BlockDustParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, BlockState var14) {
        super(var1, var2, var4, var6, var8, var10, var12, var14);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
    }
}


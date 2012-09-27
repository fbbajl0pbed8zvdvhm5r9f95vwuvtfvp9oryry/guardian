package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class RedstoneLampBlock extends Block {
    private final boolean lit;

    public RedstoneLampBlock(int var1, boolean var2) {
        super(var1, 211, Material.REDSTONE_LAMP);
        this.lit = var2;
        if (var2) {
            this.setLight(1.0F);
            this.sprite++;
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            if (this.lit && !var1.hasNeighborSignal(var2, var3, var4)) {
                var1.scheduleTick(var2, var3, var4, this.id, 4);
            } else if (!this.lit && var1.hasNeighborSignal(var2, var3, var4)) {
                var1.setBlock(var2, var3, var4, Block.LIT_REDSTONE_LAMP.id);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            if (this.lit && !var1.hasNeighborSignal(var2, var3, var4)) {
                var1.scheduleTick(var2, var3, var4, this.id, 4);
            } else if (!this.lit && var1.hasNeighborSignal(var2, var3, var4)) {
                var1.setBlock(var2, var3, var4, Block.LIT_REDSTONE_LAMP.id);
            }
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer && this.lit && !var1.hasNeighborSignal(var2, var3, var4)) {
            var1.setBlock(var2, var3, var4, Block.REDSTONE_LAMP.id);
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.REDSTONE_LAMP.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Block.REDSTONE_LAMP.id;
    }

    @Override
    public int getOpacity(int var1, int var2, int var3, int var4, int var5, boolean var6) {
        return !this.lit ? Block.LIT_REDSTONE_LAMP.getOpacity(var1, var2, var3, var4, var5, var6) : super.getOpacity(var1, var2, var3, var4, var5, var6);
    }
}


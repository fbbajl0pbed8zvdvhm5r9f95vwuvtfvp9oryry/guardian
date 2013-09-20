package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.world.World;

public class FallingBlock extends Block {
    public static boolean fallImmediately;

    public FallingBlock() {
        super(Material.SAND);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    public FallingBlock(Material var1) {
        super(var1);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            this.tryFall(var1, var2, var3, var4);
        }
    }

    private void tryFall(World var1, int var2, int var3, int var4) {
        int var5 = var2;
        int var6 = var3;
        int var7 = var4;
        if (canFallThrough(var1, var5, var6 - 1, var7) && var6 >= 0) {
            byte var8 = 32;
            if (fallImmediately || !var1.isAreaLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
                var1.removeBlock(var2, var3, var4);

                while (canFallThrough(var1, var2, var3 - 1, var4) && var3 > 0) {
                    var3--;
                }

                if (var3 > 0) {
                    var1.setBlock(var2, var3, var4, this);
                }
            } else if (!var1.isMultiplayer) {
                FallingBlockEntity var9 = new FallingBlockEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, this, var1.getBlockMetadata(var2, var3, var4));
                this.beforeStartFalling(var9);
                var1.addEntity(var9);
            }
        }
    }

    protected void beforeStartFalling(FallingBlockEntity var1) {
    }

    @Override
    public int getTickRate(World var1) {
        return 2;
    }

    public static boolean canFallThrough(World var0, int var1, int var2, int var3) {
        Block var4 = var0.getBlock(var1, var2, var3);
        if (var4.material == Material.AIR) {
            return true;
        }

        if (var4 == Blocks.FIRE) {
            return true;
        }

        Material var5 = var4.material;
        return var5 == Material.WATER ? true : var5 == Material.LAVA;
    }

    public void onTickFallingBlockEntity(World var1, int var2, int var3, int var4, int var5) {
    }
}


package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class SandBlock extends Block {
    public static boolean field_318 = false;

    public SandBlock(int var1, int var2) {
        super(var1, var2, Material.SAND);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    public SandBlock(int var1, int var2, Material var3) {
        super(var1, var2, var3);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        var1.method_3599(var2, var3, var4, this.id, this.method_473());
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        var1.method_3599(var2, var3, var4, this.id, this.method_473());
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            this.method_381(var1, var2, var3, var4);
        }
    }

    private void method_381(World var1, int var2, int var3, int var4) {
        int var5 = var2;
        int var6 = var3;
        int var7 = var4;
        if (method_380(var1, var5, var6 - 1, var7) && var6 >= 0) {
            byte var8 = 32;
            if (field_318 || !var1.isRegionLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
                var1.method_3690(var2, var3, var4, 0);

                while (method_380(var1, var2, var3 - 1, var4) && var3 > 0) {
                    var3--;
                }

                if (var3 > 0) {
                    var1.method_3690(var2, var3, var4, this.id);
                }
            } else if (!var1.isClient) {
                FallingBlockEntity var9 = new FallingBlockEntity(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, this.id, var1.getBlockData(var2, var3, var4));
                this.method_4173(var9);
                var1.spawnEntity(var9);
            }
        }
    }

    protected void method_4173(FallingBlockEntity var1) {
    }

    @Override
    public int method_473() {
        return 5;
    }

    public static boolean method_380(World var0, int var1, int var2, int var3) {
        int var4 = var0.getBlock(var1, var2, var3);
        if (var4 == 0) {
            return true;
        }

        if (var4 == Block.FIRE.id) {
            return true;
        }

        Material var5 = Block.BLOCKS[var4].material;
        return var5 == Material.WATER ? true : var5 == Material.LAVA;
    }

    public void method_4174(World var1, int var2, int var3, int var4, int var5) {
    }
}


package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class MyceliumBlock extends Block {
    protected MyceliumBlock(int var1) {
        super(var1, Material.GRASS);
        this.field_439 = 77;
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        if (var1 == 1) {
            return 78;
        } else {
            return var1 == 0 ? 2 : 77;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_439(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return 78;
        }

        if (var5 == 0) {
            return 2;
        }

        Material var6 = var1.getMaterial(var2, var3 + 1, var4);
        return var6 != Material.SNOW_LAYER && var6 != Material.SNOW ? 77 : 68;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            if (var1.method_3720(var2, var3 + 1, var4) < 4 && Block.field_494[var1.getBlock(var2, var3 + 1, var4)] > 2) {
                var1.method_3690(var2, var3, var4, Block.DIRT.id);
            } else if (var1.method_3720(var2, var3 + 1, var4) >= 9) {
                for (int var6 = 0; var6 < 4; var6++) {
                    int var7 = var2 + var5.nextInt(3) - 1;
                    int var8 = var3 + var5.nextInt(5) - 3;
                    int var9 = var4 + var5.nextInt(3) - 1;
                    int var10 = var1.getBlock(var7, var8 + 1, var9);
                    if (var1.getBlock(var7, var8, var9) == Block.DIRT.id && var1.method_3720(var7, var8 + 1, var9) >= 4 && Block.field_494[var10] <= 2) {
                        var1.method_3690(var7, var8, var9, this.id);
                    }
                }
            }
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.DIRT.method_398(0, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        super.spawnParticles(var1, var2, var3, var4, var5);
        if (var5.nextInt(10) == 0) {
            var1.spawnParticle("townaura", var2 + var5.nextFloat(), var3 + 1.1F, var4 + var5.nextFloat(), 0.0, 0.0, 0.0);
        }
    }
}


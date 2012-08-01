package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class LogBlock extends Block {
    public static final String[] field_510 = new String[]{"oak", "spruce", "birch", "jungle"};

    protected LogBlock(int var1) {
        super(var1, Material.WOOD);
        this.field_439 = 20;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getBlockType() {
        return 31;
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.LOG.id;
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        byte var7 = 4;
        int var8 = var7 + 1;
        if (var1.isRegionLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
            for (int var9 = -var7; var9 <= var7; var9++) {
                for (int var10 = -var7; var10 <= var7; var10++) {
                    for (int var11 = -var7; var11 <= var7; var11++) {
                        int var12 = var1.getBlock(var2 + var9, var3 + var10, var4 + var11);
                        if (var12 == Block.LEAVES.id) {
                            int var13 = var1.getBlockData(var2 + var9, var3 + var10, var4 + var11);
                            if ((var13 & 8) == 0) {
                                var1.method_3682(var2 + var9, var3 + var10, var4 + var11, var13 | 8);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = var1.getBlockData(var2, var3, var4) & 3;
        int var7 = PistonBlock.method_555(var1, var2, var3, var4, (PlayerEntity)var5);
        byte var8 = 0;
        switch (var7) {
            case 0:
            case 1:
                var8 = 0;
                break;
            case 2:
            case 3:
                var8 = 8;
                break;
            case 4:
            case 5:
                var8 = 4;
        }

        var1.method_3672(var2, var3, var4, var6 | var8);
    }

    @Override
    public int method_396(int var1, int var2) {
        int var3 = var2 & 12;
        int var4 = var2 & 3;
        if (var3 != 0 || var1 != 1 && var1 != 0) {
            if (var3 != 4 || var1 != 5 && var1 != 4) {
                if (var3 != 8 || var1 != 2 && var1 != 3) {
                    if (var4 == 1) {
                        return 116;
                    } else if (var4 == 2) {
                        return 117;
                    } else {
                        return var4 == 3 ? 153 : 20;
                    }
                } else {
                    return 21;
                }
            } else {
                return 21;
            }
        } else {
            return 21;
        }
    }

    @Override
    protected int method_431(int var1) {
        return var1 & 3;
    }

    public static int method_495(int var0) {
        return var0 & 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(this.id, 1, method_495(var1));
    }
}


package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class LeadItem extends Item {
    public LeadItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        if (Block.BLOCKS[var11] == null || Block.BLOCKS[var11].getBlockType() != 11) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        method_6331(var2, var3, var4, var5, var6);
        return true;
    }

    public static boolean method_6331(PlayerEntity var0, World var1, int var2, int var3, int var4) {
        LeashKnotEntity var5 = LeashKnotEntity.method_6104(var1, var2, var3, var4);
        boolean var6 = false;
        double var7 = 7.0;
        List var9 = var1.getEntitiesInBox(
            MobEntity.class, Box.getLocalPool().getOrCreate(var2 - var7, var3 - var7, var4 - var7, var2 + var7, var3 + var7, var4 + var7)
        );
        if (var9 != null) {
            for (MobEntity var11 : var9) {
                if (var11.isLeashed() && var11.getLeashOwner() == var0) {
                    if (var5 == null) {
                        var5 = LeashKnotEntity.method_6103(var1, var2, var3, var4);
                    }

                    var11.attachLeash(var5, true);
                    var6 = true;
                }
            }
        }

        return var6;
    }
}


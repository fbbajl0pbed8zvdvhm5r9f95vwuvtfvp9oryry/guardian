package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class LeadItem extends Item {
    public LeadItem() {
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        Block var9 = var3.getBlockState(var4).getBlock();
        if (var9 instanceof FenceBlock) {
            if (var3.isClient) {
                return true;
            }

            attachLead(var2, var3, var4);
            return true;
        } else {
            return false;
        }
    }

    public static boolean attachLead(PlayerEntity var0, World var1, BlockPos var2) {
        LeadKnotEntity var3 = LeadKnotEntity.getOrCreate(var1, var2);
        boolean var4 = false;
        double var5 = 7.0;
        int var7 = var2.getX();
        int var8 = var2.getY();
        int var9 = var2.getZ();

        for (MobEntity var12 : var1.getEntitiesOfType(MobEntity.class, new Box(var7 - var5, var8 - var5, var9 - var5, var7 + var5, var8 + var5, var9 + var5))) {
            if (var12.isLeashed() && var12.getLeashHolder() == var0) {
                if (var3 == null) {
                    var3 = LeadKnotEntity.attatch(var1, var2);
                }

                var12.attachLeash(var3, true);
                var4 = true;
            }
        }

        return var4;
    }
}


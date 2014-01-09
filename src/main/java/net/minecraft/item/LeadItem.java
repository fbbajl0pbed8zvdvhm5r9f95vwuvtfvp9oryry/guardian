package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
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
        Block var9 = var3.getBlock(var4);
        if (var9.getRenderType() == 11) {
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
        LeadKnotEntity var3 = LeadKnotEntity.getOrCreate(var1, var2.getX(), var2.getY(), var2.getZ());
        boolean var4 = false;
        double var5 = 7.0;
        List var7 = var1.getEntitiesOfType(
            MobEntity.class, new Box(var2.getX() - var5, var2.getY() - var5, var2.getZ() - var5, var2.getX() + var5, var2.getY() + var5, var2.getZ() + var5)
        );
        if (var7 != null) {
            for (MobEntity var9 : var7) {
                if (var9.isLeashed() && var9.getLeashHolder() == var0) {
                    if (var3 == null) {
                        var3 = LeadKnotEntity.attatch(var1, var2.getX(), var2.getY(), var2.getZ());
                    }

                    var9.attachLeash(var3, true);
                    var4 = true;
                }
            }
        }

        return var4;
    }
}


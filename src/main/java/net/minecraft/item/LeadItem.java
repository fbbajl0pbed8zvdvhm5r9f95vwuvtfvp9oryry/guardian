package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class LeadItem extends Item {
    public LeadItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        if (Block.BY_ID[var11] == null || Block.BY_ID[var11].getRenderType() != 11) {
            return false;
        }

        if (var3.isMultiplayer) {
            return true;
        }

        LeadKnotEntity var12 = LeadKnotEntity.getOrCreate(var3, var4, var5, var6);
        double var13 = 7.0;
        List var15 = var3.getEntitiesOfType(
            MobEntity.class, Box.getPool().create(var4 - var13, var5 - var13, var6 - var13, var4 + var13, var5 + var13, var6 + var13)
        );
        if (var15 != null) {
            for (MobEntity var17 : var15) {
                if (var17.isLeashed() && var17.getLeashHolder() == var2) {
                    if (var12 == null) {
                        var12 = LeadKnotEntity.attatch(var3, var4, var5, var6);
                    }

                    var17.attachLeash(var12, true);
                }
            }
        }

        return true;
    }
}


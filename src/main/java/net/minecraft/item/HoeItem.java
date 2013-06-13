package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class HoeItem extends Item {
    protected Item__Tier tier;

    public HoeItem(int var1, Item__Tier var2) {
        super(var1);
        this.tier = var2;
        this.maxStackSize = 1;
        this.setMaxDamage(var2.getDurability());
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        int var11 = var3.getBlock(var4, var5, var6);
        int var12 = var3.getBlock(var4, var5 + 1, var6);
        if (var7 != 0 && var12 == 0 && (var11 == Block.GRASS.id || var11 == Block.DIRT.id)) {
            Block var13 = Block.FARMLAND;
            var3.playSound(
                var4 + 0.5F, var5 + 0.5F, var6 + 0.5F, var13.sounds.getStepping(), (var13.sounds.getVolume() + 1.0F) / 2.0F, var13.sounds.getPitch() * 0.8F
            );
            if (var3.isMultiplayer) {
                return true;
            }

            var3.setBlock(var4, var5, var6, var13.id);
            var1.takeDamageAndBreak(1, var2);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public String getTierName() {
        return this.tier.toString();
    }
}


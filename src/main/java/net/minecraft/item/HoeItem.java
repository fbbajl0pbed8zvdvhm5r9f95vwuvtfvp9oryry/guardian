package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HoeItem extends Item {
    protected Item__Tier tier;

    public HoeItem(Item__Tier var1) {
        this.tier = var1;
        this.maxStackSize = 1;
        this.setMaxDamage(var1.getDurability());
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (!var2.canUseItemOn(var4.offset(var5), var5, var1)) {
            return false;
        }

        Block var9 = var3.getBlockState(var4).getBlock();
        if (var5 != Direction.DOWN && var3.getBlockState(var4.up()).getBlock().getMaterial() == Material.AIR && (var9 == Blocks.GRASS || var9 == Blocks.DIRT)) {
            Block var10 = Blocks.FARMLAND;
            var3.playSound(
                var4.getX() + 0.5F,
                var4.getY() + 0.5F,
                var4.getZ() + 0.5F,
                var10.sounds.getStepping(),
                (var10.sounds.getVolume() + 1.0F) / 2.0F,
                var10.sounds.getPitch() * 0.8F
            );
            if (var3.isClient) {
                return true;
            }

            var3.setBlockState(var4, var10.defaultState());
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


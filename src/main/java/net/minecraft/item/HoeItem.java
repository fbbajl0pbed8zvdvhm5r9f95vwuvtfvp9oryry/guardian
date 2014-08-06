package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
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

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        if (var5 != Direction.DOWN && var3.getBlockState(var4.up()).getBlock().getMaterial() == Material.AIR) {
            if (var10 == Blocks.GRASS) {
                return this.tillBlock(var1, var2, var3, var4, Blocks.FARMLAND.defaultState());
            }

            if (var10 == Blocks.DIRT) {
                switch ((DirtBlock__Variant)var9.get(DirtBlock.VARIANT)) {
                    case DIRT:
                        return this.tillBlock(var1, var2, var3, var4, Blocks.FARMLAND.defaultState());
                    case COARSE_DIRT:
                        return this.tillBlock(var1, var2, var3, var4, Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.DIRT));
                }
            }
        }

        return false;
    }

    protected boolean tillBlock(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, BlockState var5) {
        var3.playSound(
            var4.getX() + 0.5F,
            var4.getY() + 0.5F,
            var4.getZ() + 0.5F,
            var5.getBlock().sounds.getStepping(),
            (var5.getBlock().sounds.getVolume() + 1.0F) / 2.0F,
            var5.getBlock().sounds.getPitch() * 0.8F
        );
        if (var3.isClient) {
            return true;
        }

        var3.setBlockState(var4, var5);
        var1.takeDamageAndBreak(1, var2);
        return true;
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


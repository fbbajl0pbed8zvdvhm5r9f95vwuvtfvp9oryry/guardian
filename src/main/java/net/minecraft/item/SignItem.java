package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SignItem extends Item {
    public SignItem() {
        this.maxStackSize = 16;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 == Direction.DOWN) {
            return false;
        }

        if (!var3.getBlockState(var4).getBlock().getMaterial().isSolid()) {
            return false;
        }

        var4 = var4.offset(var5);
        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (!Blocks.STANDING_SIGN.canBePlaced(var3, var4)) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        if (var5 == Direction.UP) {
            int var9 = MathHelper.floor((var2.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            var3.setBlockState(var4, Blocks.STANDING_SIGN.defaultState().set(StandingSignBlock.ROTATION, var9), 3);
        } else {
            var3.setBlockState(var4, Blocks.WALL_SIGN.defaultState().set(WallSignBlock.FACING, var5), 3);
        }

        var1.size--;
        BlockEntity var11 = var3.getBlockEntity(var4);
        if (var11 instanceof SignBlockEntity && !BlockItem.setBlockNbt(var3, var4, var1)) {
            var2.openSignEditor((SignBlockEntity)var11);
        }

        return true;
    }
}


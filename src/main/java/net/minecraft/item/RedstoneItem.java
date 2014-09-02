package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class RedstoneItem extends Item {
    public RedstoneItem() {
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        boolean var9 = var3.getBlockState(var4).getBlock().isReplaceable(var3, var4);
        BlockPos var10 = var9 ? var4 : var4.offset(var5);
        if (!var2.canModify(var10, var5, var1)) {
            return false;
        } else {
            Block var11 = var3.getBlockState(var10).getBlock();
            if (!var3.canBlockBePlaced(var11, var10, false, var5, null, var1)) {
                return false;
            } else if (Blocks.REDSTONE_WIRE.canBePlacedAtPos(var3, var10)) {
                var1.count--;
                var3.setBlockState(var10, Blocks.REDSTONE_WIRE.getDefaultState());
                return true;
            } else {
                return false;
            }
        }
    }
}


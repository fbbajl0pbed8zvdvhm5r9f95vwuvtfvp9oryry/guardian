package net.minecraft.item;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BedItem extends Item {
    public BedItem() {
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.isClient) {
            return true;
        }

        if (var5 != Direction.UP) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        boolean var11 = var10.isReplaceable(var3, var4);
        if (!var11) {
            var4 = var4.up();
        }

        int var12 = MathHelper.floor(var2.yaw * 4.0F / 360.0F + 0.5) & 3;
        Direction var13 = Direction.fromHorizontal(var12);
        BlockPos var14 = var4.offset(var13);
        if (var2.canModify(var4, var5, var1) && var2.canModify(var14, var5, var1)) {
            boolean var15 = var3.getBlockState(var14).getBlock().isReplaceable(var3, var14);
            boolean var16 = var11 || var3.isAir(var4);
            boolean var17 = var15 || var3.isAir(var14);
            if (var16 && var17 && World.isOpaque(var3, var4.down()) && World.isOpaque(var3, var14.down())) {
                BlockState var18 = Blocks.BED
                    .getDefaultState()
                    .with(BedBlock.OCCUPIED, false)
                    .with(BedBlock.FACING, var13)
                    .with(BedBlock.BED_TYPE, BedPart.FOOT);
                if (var3.setBlockState(var4, var18, 3)) {
                    BlockState var19 = var18.with(BedBlock.BED_TYPE, BedPart.HEAD);
                    var3.setBlockState(var14, var19, 3);
                }

                var1.count--;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}


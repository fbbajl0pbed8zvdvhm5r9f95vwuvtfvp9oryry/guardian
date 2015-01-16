package net.minecraft.item;

import net.minecraft.block.BedBlock;
import net.minecraft.block.BedBlock__Part;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BedItem extends Item {
    public BedItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.isClient) {
            return true;
        }

        if (var5 != Direction.UP) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        boolean var11 = var10.canBeReplaced(var3, var4);
        if (!var11) {
            var4 = var4.up();
        }

        int var12 = MathHelper.floor(var2.yaw * 4.0F / 360.0F + 0.5) & 3;
        Direction var13 = Direction.byIdHorizontal(var12);
        BlockPos var14 = var4.offset(var13);
        if (var2.canUseItemOn(var4, var5, var1) && var2.canUseItemOn(var14, var5, var1)) {
            boolean var15 = var3.getBlockState(var14).getBlock().canBeReplaced(var3, var14);
            boolean var16 = var11 || var3.isAir(var4);
            boolean var17 = var15 || var3.isAir(var14);
            if (var16 && var17 && World.hasSolidTop(var3, var4.down()) && World.hasSolidTop(var3, var14.down())) {
                BlockState var18 = Blocks.BED.defaultState().set(BedBlock.OCCUPIED, false).set(BedBlock.FACING, var13).set(BedBlock.PART, BedBlock__Part.FOOT);
                if (var3.setBlockState(var4, var18, 3)) {
                    BlockState var19 = var18.set(BedBlock.PART, BedBlock__Part.HEAD);
                    var3.setBlockState(var14, var19, 3);
                }

                var1.size--;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}


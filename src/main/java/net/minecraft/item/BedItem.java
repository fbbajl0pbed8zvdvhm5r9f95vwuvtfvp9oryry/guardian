package net.minecraft.item;

import net.minecraft.block.Blocks;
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

        var4 = var4.up();
        int var9 = MathHelper.floor(var2.yaw * 4.0F / 360.0F + 0.5) & 3;
        Direction var10 = Direction.byIdHorizontal(var9);
        BlockPos var11 = var4.offset(var10);
        if (!var2.canUseItemOn(var4, var5, var1) || !var2.canUseItemOn(var11, var5, var1)) {
            return false;
        }

        if (var3.isAir(var4) && var3.isAir(var11) && World.hasSolidTop(var3, var4.down()) && World.hasSolidTop(var3, var11.down())) {
            int var12 = var10.getIdHorizontal();
            if (var3.setBlockWithMetadata(var4, Blocks.BED, var12, 3)) {
                var3.setBlockWithMetadata(var11, Blocks.BED, var12 | 8, 3);
            }

            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}


package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class WheatSeedsItem extends Item {
    private Block plantBlock;
    private Block soilBlock;

    public WheatSeedsItem(Block var1, Block var2) {
        this.plantBlock = var1;
        this.soilBlock = var2;
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 != Direction.UP) {
            return false;
        } else if (!var2.canUseItemOn(var4.offset(var5), var5, var1)) {
            return false;
        } else if (var3.getBlockState(var4).getBlock() == this.soilBlock && var3.isAir(var4.up())) {
            var3.setBlockState(var4.up(), this.plantBlock.defaultState());
            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}


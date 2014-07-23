package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class CropItem extends FoodItem {
    private Block plant;
    private Block soil;

    public CropItem(int var1, float var2, Block var3, Block var4) {
        super(var1, var2, false);
        this.plant = var3;
        this.soil = var4;
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 != Direction.UP) {
            return false;
        } else if (!var2.canUseItemOn(var4.offset(var5), var5, var1)) {
            return false;
        } else if (var3.getBlockState(var4).getBlock() == this.soil && var3.isAir(var4.up())) {
            var3.setBlockState(var4.up(), this.plant.defaultState());
            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}


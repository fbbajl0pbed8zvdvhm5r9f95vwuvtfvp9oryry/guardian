package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SeedItem extends Item {
    private Block crop;
    private Block soil;

    public SeedItem(Block var1, Block var2) {
        this.crop = var1;
        this.soil = var2;
        this.setItemGroup(ItemGroup.MATERIALS);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 != Direction.UP) {
            return false;
        } else if (!var2.canModify(var4.offset(var5), var5, var1)) {
            return false;
        } else if (var3.getBlockState(var4).getBlock() == this.soil && var3.isAir(var4.up())) {
            var3.setBlockState(var4.up(), this.crop.getDefaultState());
            var1.count--;
            return true;
        } else {
            return false;
        }
    }
}


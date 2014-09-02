package net.minecraft.block;

import net.minecraft.class_4995;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class RedstoneBlock extends class_4995 {
    public RedstoneBlock(MaterialColor var1) {
        super(var1);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return 15;
    }
}


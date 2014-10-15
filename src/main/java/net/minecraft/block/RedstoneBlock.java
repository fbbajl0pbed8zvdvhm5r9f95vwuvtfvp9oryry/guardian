package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class RedstoneBlock extends Block {
    public RedstoneBlock(Material var1, MaterialColor var2) {
        super(var1, var2);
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


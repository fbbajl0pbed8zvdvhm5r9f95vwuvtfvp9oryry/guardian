package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class RedstoneBlock extends Block {
    public RedstoneBlock(Material var1, MapColor var2) {
        super(var1, var2);
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return 15;
    }
}


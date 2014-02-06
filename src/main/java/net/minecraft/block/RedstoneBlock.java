package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class RedstoneBlock extends MineralBlock {
    public RedstoneBlock(MapColor var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return 15;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}


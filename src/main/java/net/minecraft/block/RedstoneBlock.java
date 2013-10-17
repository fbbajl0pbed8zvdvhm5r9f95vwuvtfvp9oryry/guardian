package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.item.CreativeModeTab;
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
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return 15;
    }
}


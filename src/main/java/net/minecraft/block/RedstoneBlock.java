package net.minecraft.block;

import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.BlockView;

public class RedstoneBlock extends MetalBlockBlock {
    public RedstoneBlock(MaterialColor var1) {
        super(var1);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return 15;
    }
}


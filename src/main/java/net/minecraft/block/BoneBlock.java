package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;

public class BoneBlock extends AxisBlock {
    public BoneBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setSounds(BlockSounds.STONE);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }
}


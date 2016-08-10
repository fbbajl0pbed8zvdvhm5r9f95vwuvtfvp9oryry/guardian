package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.item.CreativeModeTab;

public class BoneBlock extends AxisBlock {
    public BoneBlock() {
        super(Material.STONE, MapColor.SAND);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setSounds(BlockSounds.STONE);
    }
}


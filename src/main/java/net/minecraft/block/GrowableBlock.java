package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

public abstract class GrowableBlock extends Block {
    public GrowableBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
    }

    public abstract StemBlock getStemBlock();

    public abstract AttachedPlantStem getAttachedPlantStem();
}


package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;

public enum class_2186 {
    YELLOW,
    RED;

    public FlowerBlock method_8789() {
        return this == YELLOW ? Blocks.YELLOW_FLOWER : Blocks.RED_FLOWER;
    }
}


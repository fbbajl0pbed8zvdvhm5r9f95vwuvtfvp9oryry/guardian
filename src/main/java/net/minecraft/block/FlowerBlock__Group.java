package net.minecraft.block;

public enum FlowerBlock__Group {
    YELLOW,
    RED;

    public FlowerBlock getBlock() {
        return this == YELLOW ? Blocks.YELLOW_FLOWER : Blocks.RED_FLOWER;
    }
}


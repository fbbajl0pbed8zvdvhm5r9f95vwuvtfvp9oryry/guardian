package net.minecraft.item;

public class PistonBlockItem extends BlockItem {
    public PistonBlockItem(int var1) {
        super(var1);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return 7;
    }
}


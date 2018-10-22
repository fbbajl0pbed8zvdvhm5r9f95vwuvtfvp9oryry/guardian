package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class SandBlock extends FallingBlock {
    private final int field_18461;

    public SandBlock(int i, Block.Builder builder) {
        super(builder);
        this.field_18461 = i;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState state) {
        return this.field_18461;
    }
}


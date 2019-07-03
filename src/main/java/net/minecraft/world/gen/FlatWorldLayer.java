package net.minecraft.world.gen;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.registry.Registry;

public class FlatWorldLayer {
    private final BlockState state;
    private final int size;
    private int y;

    public FlatWorldLayer(int i, Block block) {
        this.size = i;
        this.state = block.defaultState();
    }

    public int getSize() {
        return this.size;
    }

    public BlockState getBlockState() {
        return this.state;
    }

    public int getY() {
        return this.y;
    }

    public void setY(int i) {
        this.y = i;
    }

    @Override
    public String toString() {
        return (this.size != 1 ? this.size + "*" : "") + Registry.BLOCK.getKey(this.state.getBlock());
    }
}


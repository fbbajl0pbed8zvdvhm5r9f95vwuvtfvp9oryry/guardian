package net.minecraft.world.gen.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;

public class FlatWorldLayer {
    private final int biomeId;
    private BlockState state;
    private int size = 1;
    private int y;

    public FlatWorldLayer(int i, Block block) {
        this(3, i, block);
    }

    public FlatWorldLayer(int i, int j, Block block) {
        this.biomeId = i;
        this.size = j;
        this.state = block.defaultState();
    }

    public FlatWorldLayer(int i, int j, Block block, int k) {
        this(i, j, block);
        this.state = block.getStateFromMetadata(k);
    }

    public int getSize() {
        return this.size;
    }

    public BlockState getBlockState() {
        return this.state;
    }

    private Block getBlock() {
        return this.state.getBlock();
    }

    private int getBlockMetadata() {
        return this.state.getBlock().getMetadataFromState(this.state);
    }

    public int getY() {
        return this.y;
    }

    public void setY(int i) {
        this.y = i;
    }

    @Override
    public String toString() {
        String string;
        if (this.biomeId >= 3) {
            Identifier identifier = Block.REGISTRY.getKey(this.getBlock());
            string = identifier == null ? "null" : identifier.toString();
            if (this.size > 1) {
                string = this.size + "*" + string;
            }
        } else {
            string = Integer.toString(Block.getId(this.getBlock()));
            if (this.size > 1) {
                string = this.size + "x" + string;
            }
        }

        int i = this.getBlockMetadata();
        if (i > 0) {
            string = string + ":" + i;
        }

        return string;
    }
}


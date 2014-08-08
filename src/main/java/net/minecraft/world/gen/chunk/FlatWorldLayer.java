package net.minecraft.world.gen.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;

public class FlatWorldLayer {
    private final int biomeId;
    private BlockState state;
    private int size = 1;
    private int y;

    public FlatWorldLayer(int var1, Block var2) {
        this(3, var1, var2);
    }

    public FlatWorldLayer(int var1, int var2, Block var3) {
        this.biomeId = var1;
        this.size = var2;
        this.state = var3.defaultState();
    }

    public FlatWorldLayer(int var1, int var2, Block var3, int var4) {
        this(var1, var2, var3);
        this.state = var3.getStateFromMetadata(var4);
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

    public void setY(int var1) {
        this.y = var1;
    }

    @Override
    public String toString() {
        String var1;
        if (this.biomeId >= 3) {
            Identifier var2 = (Identifier)Block.REGISTRY.getKey(this.getBlock());
            var1 = var2 == null ? "null" : var2.toString();
            if (this.size > 1) {
                var1 = this.size + "*" + var1;
            }
        } else {
            var1 = Integer.toString(Block.getId(this.getBlock()));
            if (this.size > 1) {
                var1 = this.size + "x" + var1;
            }
        }

        int var3 = this.getBlockMetadata();
        if (var3 > 0) {
            var1 = var1 + ":" + var3;
        }

        return var1;
    }
}


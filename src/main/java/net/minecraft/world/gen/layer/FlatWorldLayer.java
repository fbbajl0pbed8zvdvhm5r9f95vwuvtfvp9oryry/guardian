package net.minecraft.world.gen.layer;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;

public class FlatWorldLayer {
    private final int field_10179;
    private BlockState blockState;
    private int thickness = 1;
    private int field_4956;

    public FlatWorldLayer(int var1, Block var2) {
        this(3, var1, var2);
    }

    public FlatWorldLayer(int var1, int var2, Block var3) {
        this.field_10179 = var1;
        this.thickness = var2;
        this.blockState = var3.getDefaultState();
    }

    public FlatWorldLayer(int var1, int var2, Block var3, int var4) {
        this(var1, var2, var3);
        this.blockState = var3.stateFromData(var4);
    }

    public int getThickness() {
        return this.thickness;
    }

    public BlockState getBlockState() {
        return this.blockState;
    }

    private Block getBlock() {
        return this.blockState.getBlock();
    }

    private int getBlockData() {
        return this.blockState.getBlock().getData(this.blockState);
    }

    public int method_4111() {
        return this.field_4956;
    }

    public void setLayerLevel(int var1) {
        this.field_4956 = var1;
    }

    @Override
    public String toString() {
        String var1;
        if (this.field_10179 >= 3) {
            Identifier var2 = (Identifier)Block.REGISTRY.getIdentifier(this.getBlock());
            var1 = var2 == null ? "null" : var2.toString();
            if (this.thickness > 1) {
                var1 = this.thickness + "*" + var1;
            }
        } else {
            var1 = Integer.toString(Block.getIdByBlock(this.getBlock()));
            if (this.thickness > 1) {
                var1 = this.thickness + "x" + var1;
            }
        }

        int var3 = this.getBlockData();
        if (var3 > 0) {
            var1 = var1 + ":" + var3;
        }

        return var1;
    }
}


package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_43 extends class_53 {
    private int field_23059 = -1;

    public class_43(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
    }

    public static BlockBox method_97(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 3, 4, 2, var6);
        return StructurePiece.getOverlappingPiece(var1, var7) != null ? null : var7;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23059 < 0) {
            this.field_23059 = this.method_113(var1, var3);
            if (this.field_23059 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23059 - this.boundingBox.maxY + 4 - 1, 0);
        }

        this.method_62(var1, var3, 0, 0, 0, 2, 3, 1, 0, 0, false);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 0, 0, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 1, 0, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 2, 0, var3);
        this.method_56(var1, Block.WOOL.id, 15, 1, 3, 0, var3);
        this.method_56(var1, Block.TORCH.id, 0, 0, 3, 0, var3);
        this.method_56(var1, Block.TORCH.id, 0, 1, 3, 1, var3);
        this.method_56(var1, Block.TORCH.id, 0, 2, 3, 0, var3);
        this.method_56(var1, Block.TORCH.id, 0, 1, 3, -1, var3);
        return true;
    }
}


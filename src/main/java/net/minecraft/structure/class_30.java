package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.class_32;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_30 extends class_31 {
    public class_30() {
    }

    public class_30(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_39((class_27)var1, var2, var3, 1, 1);
    }

    public static class_30 method_38(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -7, 0, 5, 11, 8, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_30(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 4, 10, 7, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 1, 7, 0);
        this.method_41(var1, var2, var3, class_32.OPENING, 1, 1, 7);
        int var4 = this.getData(Blocks.STONE_STAIRS, 2);

        for (int var5 = 0; var5 < 6; var5++) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 1, 6 - var5, 1 + var5, var3);
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 2, 6 - var5, 1 + var5, var3);
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(var4), 3, 6 - var5, 1 + var5, var3);
            if (var5 < 5) {
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 1, 5 - var5, 1 + var5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 2, 5 - var5, 1 + var5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.getDefaultState(), 3, 5 - var5, 1 + var5, var3);
            }
        }

        return true;
    }
}


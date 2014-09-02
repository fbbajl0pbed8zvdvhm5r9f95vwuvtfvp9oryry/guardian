package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_22 extends class_31 {
    public class_22() {
    }

    public class_22(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_39((class_27)var1, var2, var3, 1, 1);
    }

    public static class_22 method_33(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -1, 0, 9, 5, 11, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_22(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 8, 4, 10, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 1, 1, 0);
        this.fillWithOutline(var1, var3, 1, 1, 10, 3, 3, 10, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.method_64(var1, var3, 4, 1, 1, 4, 3, 1, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 4, 1, 3, 4, 3, 3, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 4, 1, 7, 4, 3, 7, false, var2, StrongholdPieces.method_21());
        this.method_64(var1, var3, 4, 1, 9, 4, 3, 9, false, var2, StrongholdPieces.method_21());
        this.fillWithOutline(var1, var3, 4, 1, 4, 4, 3, 6, Blocks.IRON_BARS.getDefaultState(), Blocks.IRON_BARS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 5, 1, 5, 7, 3, 5, Blocks.IRON_BARS.getDefaultState(), Blocks.IRON_BARS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), 4, 3, 2, var3);
        this.setBlockState(var1, Blocks.IRON_BARS.getDefaultState(), 4, 3, 8, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.stateFromData(this.getData(Blocks.IRON_DOOR, 3)), 4, 1, 2, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.stateFromData(this.getData(Blocks.IRON_DOOR, 3) + 8), 4, 2, 2, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.stateFromData(this.getData(Blocks.IRON_DOOR, 3)), 4, 1, 8, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.stateFromData(this.getData(Blocks.IRON_DOOR, 3) + 8), 4, 2, 8, var3);
        return true;
    }
}


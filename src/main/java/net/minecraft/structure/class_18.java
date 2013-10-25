package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_18 extends class_31 {
    public class_18() {
    }

    public class_18(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.field_6236 = this.method_40(var2);
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        if (this.field_65 != 2 && this.field_65 != 3) {
            this.method_44((class_27)var1, var2, var3, 1, 1);
        } else {
            this.method_43((class_27)var1, var2, var3, 1, 1);
        }
    }

    public static class_18 method_28(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -1, 0, 5, 5, 5, var5);
        return method_42(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_18(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.isTouchingLiquid(var1, var3)) {
            return false;
        }

        this.method_64(var1, var3, 0, 0, 0, 4, 4, 4, true, var2, StrongholdPieces.method_21());
        this.method_41(var1, var2, var3, this.field_6236, 1, 1, 0);
        if (this.field_65 != 2 && this.field_65 != 3) {
            this.method_62(var1, var3, 4, 1, 1, 4, 3, 3, Blocks.AIR, Blocks.AIR, false);
        } else {
            this.method_62(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.AIR, Blocks.AIR, false);
        }

        return true;
    }
}


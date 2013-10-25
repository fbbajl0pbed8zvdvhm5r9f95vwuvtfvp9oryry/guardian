package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1268 extends class_1274 {
    public class_1268() {
    }

    public class_1268(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_4075((class_1278)var1, var2, var3, 1, 0, true);
        this.method_4076((class_1278)var1, var2, var3, 0, 1, true);
        this.method_4077((class_1278)var1, var2, var3, 0, 1, true);
    }

    public static class_1268 method_4065(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, 0, 0, 5, 7, 5, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1268(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 0, 2, 0, 4, 5, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 4, 2, 0, 4, 5, 0, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 0, 2, 4, 0, 5, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 4, 2, 4, 4, 5, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);

        for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 4; var5++) {
                this.method_72(var1, Blocks.NETHER_BRICKS, 0, var4, -1, var5, var3);
            }
        }

        return true;
    }
}


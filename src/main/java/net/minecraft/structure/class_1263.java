package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1263 extends class_1274 {
    private int field_4921;

    public class_1263() {
    }

    public class_1263(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.boundingBox = var3;
        this.field_4921 = var2.nextInt();
    }

    public static class_1263 method_4060(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -3, 0, 5, 10, 8, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1263(var6, var1, var7, var5) : null;
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_4921 = var1.getInt("Seed");
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putInt("Seed", this.field_4921);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        Random var4 = new Random(this.field_4921);

        for (int var5 = 0; var5 <= 4; var5++) {
            for (int var6 = 3; var6 <= 4; var6++) {
                int var7 = var4.nextInt(8);
                this.fillWithOutline(
                    var1, var3, var5, var6, 0, var5, var6, var7, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false
                );
            }
        }

        int var8 = var4.nextInt(8);
        this.fillWithOutline(var1, var3, 0, 5, 0, 0, 5, var8, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        var8 = var4.nextInt(8);
        this.fillWithOutline(var1, var3, 4, 5, 0, 4, 5, var8, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);

        for (int var10 = 0; var10 <= 4; var10++) {
            int var12 = var4.nextInt(5);
            this.fillWithOutline(
                var1, var3, var10, 2, 0, var10, 2, var12, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false
            );
        }

        for (int var11 = 0; var11 <= 4; var11++) {
            for (int var13 = 0; var13 <= 1; var13++) {
                int var14 = var4.nextInt(3);
                this.fillWithOutline(
                    var1, var3, var11, var13, 0, var11, var13, var14, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false
                );
            }
        }

        return true;
    }
}

